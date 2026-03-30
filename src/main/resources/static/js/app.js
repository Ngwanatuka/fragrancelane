const API_BASE_URL = '/api';

const authHeader = (multipart = false) => {
    const user = JSON.parse(localStorage.getItem('user'));
    if (user && user.token) {
        // For multipart/form-data, don't set Content-Type - let browser set it with boundary
        if (multipart) {
            return { 'Authorization': 'Bearer ' + user.token };
        }
        return { 'Authorization': 'Bearer ' + user.token, 'Content-Type': 'application/json' };
    } else {
        // For multipart/form-data, don't set Content-Type
        if (multipart) {
            return {};
        }
        return { 'Content-Type': 'application/json' };
    }
};

const getCurrentUser = () => {
    const userStr = localStorage.getItem('user');
    if (!userStr) return null;

    try {
        const user = JSON.parse(userStr);
        // Migration check: Ensure ID is numeric (Long) not String (UUID)
        if (user && user.id && typeof user.id === 'string' && user.id.length > 20) {
            console.warn("Detected legacy user ID format. Clearing session.");
            localStorage.removeItem('user');
            return null;
        }
        return user;
    } catch (e) {
        localStorage.removeItem('user');
        return null;
    }
};

const logout = () => {
    localStorage.removeItem('user');
    window.location.href = '/login.html';
};

// Guest Cart Helpers
const getGuestCart = () => {
    try {
        return JSON.parse(localStorage.getItem('guestCart')) || [];
    } catch {
        return [];
    }
};

const addToGuestCart = (product, quantity) => {
    let cart = getGuestCart();
    const existingItem = cart.find(item => item.product.id === product.id);

    const qty = Number(quantity);
    if (existingItem) {
        existingItem.quantity += qty;
    } else {
        cart.push({
            product: product,
            quantity: qty
        });
    }

    localStorage.setItem('guestCart', JSON.stringify(cart));
    updateCartBadge();
    showToast('Added to bag', 'success');
};

// Toast notification system
const showToast = (message, type = 'success') => {
    // Fallback to alert if Bootstrap is not loaded
    if (typeof bootstrap === 'undefined' || !bootstrap.Toast) {
        alert(message);
        return;
    }

    // Create toast container if it doesn't exist
    let toastContainer = document.getElementById('toast-container');
    if (!toastContainer) {
        toastContainer = document.createElement('div');
        toastContainer.id = 'toast-container';
        toastContainer.className = 'toast-container position-fixed top-0 end-0 p-3';
        toastContainer.style.zIndex = '9999';
        document.body.appendChild(toastContainer);
    }

    // Create toast element
    const toastId = 'toast-' + Date.now();
    const bgClass = type === 'success' ? 'bg-success' : type === 'error' ? 'bg-danger' : 'bg-info';
    const icon = type === 'success' ? '✓' : type === 'error' ? '✕' : 'ℹ';

    const toastHTML = `
        <div id="${toastId}" class="toast align-items-center text-white ${bgClass} border-0" role="alert" aria-live="assertive" aria-atomic="true">
            <div class="d-flex">
                <div class="toast-body">
                    <strong>${icon}</strong> ${message}
                </div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
            </div>
        </div>
    `;

    toastContainer.insertAdjacentHTML('beforeend', toastHTML);

    const toastElement = document.getElementById(toastId);

    try {
        const toast = new bootstrap.Toast(toastElement, { delay: 3000 });
        toast.show();

        // Remove toast element after it's hidden
        toastElement.addEventListener('hidden.bs.toast', () => {
            toastElement.remove();
        });
    } catch (error) {
        console.error('Error showing toast:', error);
        alert(message); // Fallback to alert
        toastElement.remove();
    }
};

const setCartBadge = (count) => {
    const cartBadges = document.querySelectorAll('.cart-badge');
    cartBadges.forEach(badge => {
        if (count > 0) {
            badge.textContent = count;
            badge.style.display = 'flex';
        } else {
            badge.style.display = 'none';
        }
    });
};

// Cart badge functions
const updateCartBadge = async () => {
    const user = getCurrentUser();
    if (!user) {
        const guestCart = getGuestCart();
        const itemCount = guestCart.reduce((sum, item) => sum + Number(item.quantity), 0);
        setCartBadge(itemCount);
        return;
    }

    try {
        const response = await fetch(`${API_BASE_URL}/cart/${user.id}`, {
            headers: authHeader()
        });

        if (response.status === 401) {
            console.warn("Session expired. Clearing session quietly.");
            localStorage.removeItem('user');
            // Re-run for guest cart
            updateCartBadge();
            return;
        }

        if (response.ok) {
            const cart = await response.json();
            const itemCount = cart.items ? cart.items.reduce((sum, item) => sum + item.quantity, 0) : 0;
            setCartBadge(itemCount);
        } else {
            setCartBadge(0);
        }
    } catch (error) {
        console.error('Error fetching cart:', error);
        setCartBadge(0);
    }
};

// Global Add to Cart Function
function addToCart(productId, quantity = 1) {
    const user = getCurrentUser();

    // Guest Mode
    if (!user) {
        fetch(`${API_BASE_URL}/products/${productId}`)
            .then(res => {
                if (!res.ok) throw new Error('Product not found');
                return res.json();
            })
            .then(product => {
                addToGuestCart(product, quantity);
            })
            .catch(err => {
                console.error(err);
                showToast('Failed to add to bag', 'error');
            });
        return;
    }

    // Logged In Mode
    fetch(`${API_BASE_URL}/cart/add`, {
        method: 'POST',
        headers: authHeader(),
        body: JSON.stringify({
            userId: user.id,
            productId: productId,
            quantity: quantity
        })
    })
        .then(res => {
            if (res.status === 401) {
                showToast("Session expired. Falling back to guest bag.", 'warning');
                localStorage.removeItem('user');
                // Try again as guest
                addToCart(productId, quantity);
                return null;
            }
            if (!res.ok) throw new Error('Failed to add to cart');
            return res.json();
        })
        .then(data => {
            if (data) {
                updateCartBadge();
                showToast('Added to bag', 'success');
            }
        })
        .catch(err => {
            console.error(err);
            if (err.message !== 'Failed to fetch') {
                showToast('Failed to add to bag', 'error');
            }
        });
}

// Merge Guest Cart into Member Cart after login
async function mergeGuestCartIntoMemberCart(userId) {
    const guestCart = getGuestCart();
    if (guestCart.length === 0) return;

    console.log(`Merging ${guestCart.length} guest items for user ${userId}`);

    const mergePromises = guestCart.map(item => {
        return fetch(`${API_BASE_URL}/cart/add`, {
            method: 'POST',
            headers: authHeader(),
            body: JSON.stringify({
                userId: userId,
                productId: item.product.id,
                quantity: item.quantity
            })
        });
    });

    try {
        await Promise.all(mergePromises);
        localStorage.removeItem('guestCart');
        console.log("Guest cart successfully merged and cleared.");
        updateCartBadge();
    } catch (error) {
        console.error("Error merging guest cart:", error);
    }
}

// Initialize cart badge and profile link on page load
document.addEventListener('DOMContentLoaded', () => {
    updateCartBadge();

    // Update Profile Link state
    const user = getCurrentUser();
    const profileLink = document.getElementById('profile-link');
    if (profileLink) {
        if (user) {
            profileLink.href = 'profile.html';
            profileLink.title = 'My Profile';
        } else {
            profileLink.href = 'login.html';
            profileLink.title = 'Login';
        }
    }
});

// Cart Quantity Management
function removeMemberItem(productId) {
    const user = getCurrentUser();
    fetch(`${API_BASE_URL}/cart/${user.id}/remove/${productId}`, {
        method: 'DELETE',
        headers: authHeader()
    }).then(() => location.reload());
}

function removeGuestItem(productId) {
    let cart = getGuestCart();
    cart = cart.filter(item => item.product.id !== productId);
    localStorage.setItem('guestCart', JSON.stringify(cart));
    location.reload();
}

function updateMemberQuantity(productId, quantity) {
    if (quantity <= 0) {
        removeMemberItem(productId);
        return;
    }
    const user = getCurrentUser();
    fetch(`${API_BASE_URL}/cart/${user.id}/update`, {
        method: 'PUT',
        headers: authHeader(),
        body: JSON.stringify({
            productId: productId,
            quantity: quantity
        })
    }).then(() => location.reload());
}

function updateGuestQuantity(productId, quantity) {
    if (quantity <= 0) {
        removeGuestItem(productId);
        return;
    }
    let cart = getGuestCart();
    const item = cart.find(i => i.product.id === productId);
    if (item) {
        item.quantity = quantity;
        localStorage.setItem('guestCart', JSON.stringify(cart));
    }
    location.reload();
}
