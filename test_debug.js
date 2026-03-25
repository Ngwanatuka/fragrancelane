const { chromium } = require('playwright');
(async () => {
    const browser = await chromium.launch({ headless: true });
    const page2 = await browser.newPage();
    await page2.route('**/api/products/2', async route => {
      route.fulfill({ json: { id: 2, name: 'Test Out Season', price: 99, seasonal: false } });
    });
    await page2.route('**/api/reviews/product/2', async route => {
      route.fulfill({ json: [] });
    });
    await page2.goto('http://localhost:8080/product-detail.html?id=2');
    await page2.waitForSelector('#product-name');
    
    // Give it a bit to render the fetch response
    await page2.waitForTimeout(2000);
    
    const html = await page2.$eval('#action-container', el => el.outerHTML);
    console.log(html);
    await browser.close();
})();
