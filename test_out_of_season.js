const { chromium } = require('playwright');

(async () => {
    let browser;
    try {
        browser = await chromium.launch({ headless: true });

        // Test 1: In Season Product
        console.log('Testing In-Season Product');
        const page1 = await browser.newPage();
        await page1.route('**/api/products/1', async route => {
            const json = {
                id: 1,
                name: 'Test In Season Perfume',
                brand: 'Test Brand',
                price: 99.99,
                description: 'Test Description',
                seasonal: true
            };
            await route.fulfill({ json });
        });
        // mock reviews
        await page1.route('**/api/reviews/product/1', async route => {
            await route.fulfill({ json: [] });
        });

        await page1.goto('http://localhost:8081/product-detail.html?id=1');

        await page1.waitForSelector('#product-name');

        // Check elements
        const addToCartBtn1 = page1.locator('button.btn-primary:has-text("Add to Cart")');
        const isDisabled1 = await addToCartBtn1.isDisabled();
        console.log(`In-Season Add to Cart Button Disabled: ${isDisabled1}`);
        if (!isDisabled1) {
            console.log("✅ SUCCESS: In-season Add to Cart is enabled.");
        } else {
            console.log("❌ FAILED: In-season Add to Cart is disabled.");
            process.exitCode = 1;
        }
        await page1.close();

        // Test 2: Out of Season Product
        console.log('\nTesting Out-Of-Season Product');
        const page2 = await browser.newPage();
        await page2.route('**/api/products/2', async route => {
            const json = {
                id: 2,
                name: 'Test Out Season Perfume',
                brand: 'Test Brand',
                price: 99.99,
                description: 'Test Description',
                seasonal: false
            };
            await route.fulfill({ json });
        });
        // mock reviews
        await page2.route('**/api/reviews/product/2', async route => {
            await route.fulfill({ json: [] });
        });

        await page2.goto('http://localhost:8081/product-detail.html?id=2');

        await page2.waitForSelector('#product-name');

        // Check elements
        const addToCartBtn2 = page2.locator('button.btn-primary:has-text("Add to Cart")');
        const inputQty2 = page2.locator('#quantity');
        const outOfSeasonText = page2.locator('text="This item is currently out of season."');

        const isDisabled2 = await addToCartBtn2.isDisabled();
        const isInputDisabled = await inputQty2.isDisabled();
        const textVisible = await outOfSeasonText.isVisible();

        console.log(`Out-Of-Season Add to Cart Button Disabled: ${isDisabled2}`);
        console.log(`Out-Of-Season Quantity Input Disabled: ${isInputDisabled}`);
        console.log(`Out-Of-Season Warning Text Visible: ${textVisible}`);

        if (isDisabled2 && isInputDisabled && textVisible) {
            console.log("✅ SUCCESS: Out-of-season logic works correctly.");
        } else {
            console.log("❌ FAILED: Out-of-season logic is incorrect.");
            process.exitCode = 1;
        }
        await page2.close();

    } catch (error) {
        console.error('Test failed:', error);
        process.exitCode = 1;
    } finally {
        if (browser) await browser.close();
    }
})();
