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
    let toastContainer = document.getElementById('toast-container');
    if (!toastContainer) {
        toastContainer = document.createElement('div');
        toastContainer.id = 'toast-container';
        Object.assign(toastContainer.style, {
            position: 'fixed', bottom: '2rem', right: '2rem',
            zIndex: '9999', display: 'flex', flexDirection: 'column', gap: '0.5rem'
        });
        document.body.appendChild(toastContainer);
    }

    const icons = { success: 'bi-bag-check-fill', error: 'bi-x-circle-fill', info: 'bi-info-circle-fill' };
    const colors = { success: '#2d6a4f', error: '#c0392b', info: '#1a6496' };
    const icon = icons[type] || icons.info;
    const color = colors[type] || colors.info;

    const toast = document.createElement('div');
    Object.assign(toast.style, {
        display: 'flex', alignItems: 'center', gap: '0.75rem',
        background: '#fff', color: '#222',
        padding: '0.75rem 1.25rem', borderRadius: '12px',
        boxShadow: '0 4px 20px rgba(0,0,0,0.12)',
        borderLeft: `4px solid ${color}`,
        fontSize: '0.9rem', fontWeight: '500',
        opacity: '0', transform: 'translateY(10px)',
        transition: 'opacity 0.3s ease, transform 0.3s ease',
        minWidth: '220px', maxWidth: '320px'
    });

    toast.innerHTML = `
        <i class="bi ${icon}" style="font-size:1.3rem;color:${color};flex-shrink:0"></i>
        <span>${message}</span>
    `;

    toastContainer.appendChild(toast);

    requestAnimationFrame(() => {
        toast.style.opacity = '1';
        toast.style.transform = 'translateY(0)';
    });

    setTimeout(() => {
        toast.style.opacity = '0';
        toast.style.transform = 'translateY(10px)';
        toast.addEventListener('transitionend', () => toast.remove());
    }, 2000);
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
function triggerAddToCartFeedback(btnEl) {
    if (!btnEl || btnEl.disabled) return;
    if (!btnEl.dataset.originalHtml) {
        btnEl.dataset.originalHtml = btnEl.innerHTML;
    }
    clearTimeout(btnEl._addedResetTimer);
    btnEl.classList.add('is-added');
    btnEl.innerHTML = '<i class="bi bi-check2" aria-hidden="true"></i><span>Added to Cart</span>';
    btnEl._addedResetTimer = setTimeout(() => {
        btnEl.classList.remove('is-added');
        if (btnEl.dataset.originalHtml) {
            btnEl.innerHTML = btnEl.dataset.originalHtml;
        }
    }, 1400);
}

function addToCart(productId, quantity = 1, triggerBtn = null) {
    const user = getCurrentUser();

    // Guest Mode
    if (!user) {
        return fetch(`${API_BASE_URL}/products/${productId}`)
            .then(res => {
                if (!res.ok) throw new Error('Product not found');
                return res.json();
            })
            .then(product => {
                addToGuestCart(product, quantity);
                triggerAddToCartFeedback(triggerBtn);
                return true;
            })
            .catch(err => {
                console.error(err);
                showToast('Failed to add to bag', 'error');
                return false;
            });
    }

    // Logged In Mode
    return fetch(`${API_BASE_URL}/cart/add`, {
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
                return addToCart(productId, quantity, triggerBtn);
            }
            if (!res.ok) throw new Error('Failed to add to cart');
            return res.json();
        })
        .then(data => {
            if (data && data !== true && data !== false) {
                updateCartBadge();
                showToast('Added to bag', 'success');
                triggerAddToCartFeedback(triggerBtn);
                return true;
            }
            return Boolean(data);
        })
        .catch(err => {
            console.error(err);
            if (err.message !== 'Failed to fetch') {
                showToast('Failed to add to bag', 'error');
            }
            return false;
        });
}

// Merge Guest Cart into Member Cart after login
async function mergeGuestCartIntoMemberCart(userId) {
    const guestCart = getGuestCart();
    if (guestCart.length === 0) return;

    const mergePromises = guestCart.map(item =>
        fetch(`${API_BASE_URL}/cart/add`, {
            method: 'POST',
            headers: authHeader(),
            body: JSON.stringify({
                userId: userId,
                productId: item.product.id,
                quantity: item.quantity
            })
        })
    );

    try {
        const results = await Promise.all(mergePromises);
        const allOk = results.every(r => r.ok);
        if (allOk) {
            localStorage.removeItem('guestCart');
            updateCartBadge();
        } else {
            console.warn('Some guest cart items failed to merge');
        }
    } catch (error) {
        console.error('Error merging guest cart:', error);
    }
}

// Initialize cart badge and profile link on page load
document.addEventListener('DOMContentLoaded', () => {
    ensureNavbarWishlistLink();
    updateCartBadge();
    updateWishlistBadge();
    syncWishlistFromServer();
    loadReviewSummaries();

    // Inject WhatsApp floating button on storefront pages (skip admin portal)
    if (!window.location.pathname.endsWith('admin.html')) {
        const waLink = document.createElement('a');
        waLink.href = 'https://wa.me/27647958934?text=' + encodeURIComponent('Hi Fragrance Lane, I need help choosing a fragrance!');
        waLink.target = '_blank';
        waLink.rel = 'noopener noreferrer';
        waLink.className = 'whatsapp-float';
        waLink.title = 'Chat with us on WhatsApp';
        waLink.setAttribute('aria-label', 'Chat with Fragrance Lane on WhatsApp');
        waLink.innerHTML = '<i class="bi bi-whatsapp"></i>';
        document.body.appendChild(waLink);
    }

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

// =========================================
// Shared Wishlist, Ratings & Luxury Product Card
// =========================================

let reviewSummariesCache = null;
let reviewSummariesPromise = null;

function escapeProductHtml(str) {
    if (str === null || str === undefined) return '';
    return String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

function getStoredWishlistIds() {
    try {
        const raw = JSON.parse(localStorage.getItem('fragranceLaneWishlist')) || [];
        return new Set(raw.map(id => String(id)));
    } catch {
        return new Set();
    }
}

function saveStoredWishlistIds(idSet) {
    try {
        localStorage.setItem('fragranceLaneWishlist', JSON.stringify(Array.from(idSet)));
    } catch {
        // Ignore storage quota errors
    }
    updateWishlistBadge(idSet.size);
}

function ensureNavbarWishlistLink() {
    if (window.location.pathname.endsWith('admin.html')) return;
    if (document.querySelector('.wishlist-nav-link')) return;

    const cartLink = document.querySelector('nav a[href="cart.html"]');
    if (!cartLink || !cartLink.parentElement) return;

    const wlLink = document.createElement('a');
    wlLink.href = 'wishlist.html';
    wlLink.className = 'text-dark fs-5 position-relative wishlist-nav-link';
    wlLink.title = 'My Wishlist';
    wlLink.setAttribute('aria-label', 'View wishlist');
    wlLink.innerHTML = `
        <i class="bi bi-heart"></i>
        <span class="position-absolute top-0 start-100 translate-middle rounded-circle wishlist-badge" style="display: none;">0</span>
    `;
    cartLink.parentElement.insertBefore(wlLink, cartLink);
}

function updateWishlistBadge(countOverride = null) {
    const count = countOverride !== null ? Number(countOverride) : getStoredWishlistIds().size;
    document.querySelectorAll('.wishlist-badge').forEach(badge => {
        if (count > 0) {
            badge.textContent = count > 99 ? '99+' : String(count);
            badge.style.display = 'flex';
        } else {
            badge.style.display = 'none';
        }
    });
}

function refreshWishlistButtons() {
    const ids = getStoredWishlistIds();
    document.querySelectorAll('.product-wishlist-btn[data-wishlist-id], .detail-wishlist-btn[data-wishlist-id]').forEach(btn => {
        const active = ids.has(String(btn.getAttribute('data-wishlist-id')));
        btn.classList.toggle('is-active', active);
        btn.setAttribute('aria-pressed', active ? 'true' : 'false');
        btn.setAttribute('aria-label', active ? 'Remove from wishlist' : 'Add to wishlist');
        const icon = btn.querySelector('i');
        if (icon) {
            icon.className = active ? 'bi bi-heart-fill' : 'bi bi-heart';
        }
        const label = btn.querySelector('.wishlist-btn-label');
        if (label) {
            label.textContent = active ? 'Saved in Wishlist' : 'Save to Wishlist';
        }
    });
    updateWishlistBadge(ids.size);
}

async function syncWishlistFromServer() {
    const user = getCurrentUser();
    if (!user || !user.id) {
        updateWishlistBadge();
        return;
    }
    try {
        const res = await fetch(`${API_BASE_URL}/wishlist/${user.id}`, {
            headers: authHeader()
        });
        if (!res.ok) return;
        const wishlist = await res.json();
        const serverIds = new Set((wishlist.products || []).map(p => String(p.id)));
        saveStoredWishlistIds(serverIds);
        refreshWishlistButtons();
    } catch {
        // Keep local wishlist state quietly if offline
    }
}

async function mergeGuestWishlistIntoMemberWishlist(userId) {
    const localIds = Array.from(getStoredWishlistIds());
    if (localIds.length === 0) {
        await syncWishlistFromServer();
        return;
    }
    try {
        await Promise.all(localIds.map(pid =>
            fetch(`${API_BASE_URL}/wishlist/${userId}/add/${pid}`, {
                method: 'POST',
                headers: authHeader()
            })
        ));
    } catch (err) {
        console.warn('Error merging guest wishlist:', err);
    }
    await syncWishlistFromServer();
}

async function fetchWishlistProducts() {
    const user = getCurrentUser();
    if (user && user.id) {
        try {
            const res = await fetch(`${API_BASE_URL}/wishlist/${user.id}`, {
                headers: authHeader()
            });
            if (res.status === 401) {
                localStorage.removeItem('user');
            } else if (res.ok) {
                const wishlist = await res.json();
                const products = wishlist.products || [];
                saveStoredWishlistIds(new Set(products.map(p => String(p.id))));
                return products;
            }
        } catch (err) {
            console.warn('Could not load member wishlist, falling back to local list:', err);
        }
    }

    const ids = Array.from(getStoredWishlistIds());
    if (ids.length === 0) return [];

    const results = await Promise.all(ids.map(id =>
        fetch(`${API_BASE_URL}/products/${id}`)
            .then(r => (r.ok ? r.json() : null))
            .catch(() => null)
    ));

    const validProducts = results.filter(Boolean);
    const validIds = new Set(validProducts.map(p => String(p.id)));
    if (validIds.size !== ids.length) {
        saveStoredWishlistIds(validIds);
    }
    return validProducts;
}

async function clearWishlist() {
    saveStoredWishlistIds(new Set());
    refreshWishlistButtons();

    const user = getCurrentUser();
    if (user && user.id) {
        try {
            await fetch(`${API_BASE_URL}/wishlist/${user.id}/clear`, {
                method: 'DELETE',
                headers: authHeader()
            });
        } catch (err) {
            console.warn('Failed to clear server wishlist:', err);
        }
    }

    showToast('Wishlist cleared', 'info');
    window.dispatchEvent(new CustomEvent('wishlist:changed', { detail: { cleared: true } }));
}

function toggleWishlist(productId, btnEl, event) {
    if (event) {
        event.preventDefault();
        event.stopPropagation();
    }

    const key = String(productId);
    const ids = getStoredWishlistIds();
    const willBeActive = !ids.has(key);

    if (willBeActive) {
        ids.add(key);
    } else {
        ids.delete(key);
    }
    saveStoredWishlistIds(ids);

    // Immediately update all matching buttons on the page
    document.querySelectorAll(`.product-wishlist-btn[data-wishlist-id="${key}"], .detail-wishlist-btn[data-wishlist-id="${key}"]`).forEach(btn => {
        btn.classList.toggle('is-active', willBeActive);
        btn.setAttribute('aria-pressed', willBeActive ? 'true' : 'false');
        btn.setAttribute('aria-label', willBeActive ? 'Remove from wishlist' : 'Add to wishlist');
        const icon = btn.querySelector('i');
        if (icon) {
            icon.className = willBeActive ? 'bi bi-heart-fill' : 'bi bi-heart';
        }
        const label = btn.querySelector('.wishlist-btn-label');
        if (label) {
            label.textContent = willBeActive ? 'Saved in Wishlist' : 'Save to Wishlist';
        }
    });

    if (btnEl) {
        btnEl.classList.remove('wishlist-pop');
        void btnEl.offsetWidth;
        btnEl.classList.add('wishlist-pop');
    }

    showToast(willBeActive ? 'Saved to wishlist' : 'Removed from wishlist', willBeActive ? 'success' : 'info');

    const user = getCurrentUser();
    if (user && user.id) {
        const method = willBeActive ? 'POST' : 'DELETE';
        const action = willBeActive ? 'add' : 'remove';
        fetch(`${API_BASE_URL}/wishlist/${user.id}/${action}/${productId}`, {
            method,
            headers: authHeader()
        }).catch(err => console.warn('Wishlist sync warning:', err));
    }

    window.dispatchEvent(new CustomEvent('wishlist:changed', {
        detail: { productId: Number(productId), active: willBeActive }
    }));
}

function formatRatingMarkup(summary, productId = null) {
    if (!summary || !summary.count || summary.count <= 0) return '';
    const avg = Number(summary.average || 0).toFixed(1);
    const count = Number(summary.count);
    const label = count === 1 ? 'review' : 'reviews';
    const inner = `
        <span class="rating-score">${avg}</span>
        <i class="bi bi-star-fill rating-star" aria-hidden="true"></i>
        <span class="rating-count">(${count} ${label})</span>
    `;
    if (productId !== null && productId !== undefined) {
        return `<a href="product-detail.html?id=${productId}#reviews-section" class="product-card-rating-link" aria-label="Read ${count} ${label}">${inner}</a>`;
    }
    return inner;
}

function hydrateProductRatings() {
    if (!reviewSummariesCache) return;
    document.querySelectorAll('.product-card-rating[data-rating-product-id]').forEach(el => {
        const id = String(el.getAttribute('data-rating-product-id'));
        const summary = reviewSummariesCache[id];
        if (summary && summary.count > 0) {
            el.innerHTML = formatRatingMarkup(summary, id);
            el.classList.remove('is-empty');
        }
    });
}

function loadReviewSummaries() {
    if (reviewSummariesPromise) return reviewSummariesPromise;
    reviewSummariesPromise = fetch(`${API_BASE_URL}/reviews/summary`)
        .then(res => (res.ok ? res.json() : {}))
        .then(data => {
            reviewSummariesCache = data || {};
            hydrateProductRatings();
            return reviewSummariesCache;
        })
        .catch(() => {
            reviewSummariesCache = {};
            return reviewSummariesCache;
        });
    return reviewSummariesPromise;
}

function extractProductSize(product) {
    const sources = [product.name || '', product.description || ''];
    for (const text of sources) {
        const match = text.match(/\b(\d{2,3})\s?ml\b/i);
        if (match) return `${match[1]}ml`;
    }
    return '100ml';
}

function extractProductNotes(product, maxNotes = 2) {
    const candidates = [];

    const addClean = (val) => {
        if (!val) return;
        const cleaned = String(val)
            .replace(/[\u{1F300}-\u{1FAFF}\u{2600}-\u{27BF}]/gu, '')
            .replace(/\s+/g, ' ')
            .trim()
            .toLowerCase();
        if (!cleaned || cleaned.length > 22) return;
        if (!candidates.includes(cleaned)) {
            candidates.push(cleaned);
        }
    };

    try {
        if (product.scentNotes) {
            const raw = String(product.scentNotes).trim();
            if (raw.startsWith('{')) {
                const parsed = JSON.parse(raw);
                const top = Array.isArray(parsed.top) ? parsed.top : [];
                const base = Array.isArray(parsed.base) ? parsed.base : [];
                const heart = Array.isArray(parsed.heart) ? parsed.heart : [];
                const notes = Array.isArray(parsed.notes) ? parsed.notes : [];

                // Pick a bright opening note plus a contrasting base/heart note
                const pickConcise = (arr) => arr.find(n => String(n).trim().length <= 18) || arr[0];
                if (top.length) addClean(pickConcise(top));
                if (base.length) addClean(pickConcise(base));
                if (candidates.length < maxNotes && heart.length) addClean(pickConcise(heart));
                if (candidates.length < maxNotes) {
                    [...top, ...heart, ...base, ...notes].forEach(addClean);
                }
            } else {
                raw.split(',').forEach(addClean);
            }
        }
    } catch {
        // Fallback below
    }

    if (candidates.length < maxNotes && product.mainAccords) {
        String(product.mainAccords).split(',').forEach(addClean);
    }

    if (candidates.length === 0) {
        candidates.push((product.category && product.category.name) ? product.category.name.toLowerCase() : 'signature scent');
    }

    return candidates.slice(0, maxNotes);
}

function getProductCardBadge(product, outOfStock, lowStock) {
    if (outOfStock) {
        return { text: 'Sold Out', className: 'product-card-badge badge-sold-out' };
    }
    if (lowStock) {
        return { text: `Only ${product.stockQuantity} Left`, className: 'product-card-badge badge-low-stock' };
    }
    if (product.seasonal) {
        return { text: 'Best Seller', className: 'product-card-badge badge-featured' };
    }
    return null;
}

function renderProductCard(product, colClasses = 'col-6 col-md-4 col-lg-3') {
    const safeName = escapeProductHtml(product.name || 'Signature Fragrance');
    const safeBrand = escapeProductHtml((product.brand || 'Fragrance Lane').trim());
    const safeConcentration = escapeProductHtml((product.fragranceType || 'Eau de Parfum').trim());
    const safeSize = escapeProductHtml(extractProductSize(product));
    const imageUrl = escapeProductHtml(product.imageUrl || 'https://via.placeholder.com/400');

    const outOfStock = product.stockQuantity !== null && product.stockQuantity !== undefined && product.stockQuantity <= 0;
    const lowStock = !outOfStock && product.stockQuantity !== null && product.stockQuantity !== undefined && product.stockQuantity <= 3;

    const badge = getProductCardBadge(product, outOfStock, lowStock);
    const badgeHtml = badge ? `<span class="${badge.className}">${escapeProductHtml(badge.text)}</span>` : '';

    const wishlistIds = getStoredWishlistIds();
    const isWishlisted = wishlistIds.has(String(product.id));

    const summary = reviewSummariesCache ? reviewSummariesCache[String(product.id)] : null;
    const ratingMarkup = formatRatingMarkup(summary, product.id);

    const notes = extractProductNotes(product, 2);
    const notesHtml = notes
        .map(note => `<a href="products.html?search=${encodeURIComponent(note)}" class="product-note-pill" title="Explore ${escapeProductHtml(note)} fragrances">${escapeProductHtml(note)}</a>`)
        .join('');

    const priceFormatted = Number(product.price || 0).toFixed(2);
    const ctaHtml = outOfStock
        ? `<button type="button" class="btn-card-cart is-sold-out" disabled><span>Sold Out</span></button>`
        : `<button type="button" class="btn-card-cart" onclick="addToCart(${product.id}, 1, this)"><i class="bi bi-bag-plus" aria-hidden="true"></i><span>Add to Cart</span></button>`;

    return `
        <div class="${colClasses}">
            <article class="card card-product h-100">
                <div class="product-card-media">
                    ${badgeHtml}
                    <button type="button"
                            class="product-wishlist-btn ${isWishlisted ? 'is-active' : ''}"
                            data-wishlist-id="${product.id}"
                            aria-label="${isWishlisted ? 'Remove from wishlist' : 'Add to wishlist'}"
                            aria-pressed="${isWishlisted ? 'true' : 'false'}"
                            onclick="toggleWishlist(${product.id}, this, event)">
                        <i class="bi ${isWishlisted ? 'bi-heart-fill' : 'bi-heart'}" aria-hidden="true"></i>
                    </button>
                    <a href="product-detail.html?id=${product.id}" class="product-card-image-link" aria-label="View ${safeName}">
                        <img src="${imageUrl}"
                             class="product-card-img"
                             loading="lazy"
                             decoding="async"
                             alt="${safeName}">
                    </a>
                </div>

                <div class="product-card-body">
                    <span class="product-card-brand">${safeBrand}</span>

                    <a href="product-detail.html?id=${product.id}" class="product-card-title-link">
                        <h3 class="product-card-title">${safeName}</h3>
                    </a>

                    <div class="product-card-meta">
                        <span>${safeConcentration}</span>
                        <span class="product-card-dot" aria-hidden="true">&bull;</span>
                        <span>${safeSize}</span>
                    </div>

                    <div class="product-card-rating ${ratingMarkup ? '' : 'is-empty'}" data-rating-product-id="${product.id}">
                        ${ratingMarkup}
                    </div>

                    <div class="product-card-notes">
                        ${notesHtml}
                    </div>

                    <div class="product-card-footer">
                        <div class="product-card-price">R ${priceFormatted}</div>
                        ${ctaHtml}
                    </div>
                </div>
            </article>
        </div>
    `;
}
