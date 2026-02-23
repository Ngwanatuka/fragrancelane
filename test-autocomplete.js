const { chromium } = require('playwright');

(async () => {
  let browser;
  try {
    browser = await chromium.launch({ headless: true });
    const page = await browser.newPage();
    
    // Create a mock user in localStorage so we aren't redirected to login
    await page.goto('http://localhost:8080/');
    await page.evaluate(() => {
        localStorage.setItem('user', JSON.stringify({id: 1, username: 'tester', email: 'test@test.com'}));
    });

    await page.goto('http://localhost:8080/checkout.html');
    
    // Wait for the page to load
    await page.waitForSelector('#address');
    
    // Type into the address field
    await page.fill('#address', 'nelson mandela square');
    
    // Wait for suggestions to show up
    await page.waitForSelector('.list-group-item.text-start');
    
    const suggestions = await page.$$('.list-group-item.text-start');
    console.log(`Found ${suggestions.length} suggestions.`);
    
    if (suggestions.length > 0) {
        const text = await suggestions[0].innerText();
        console.log(`First suggestion: ${text}`);
         
        // Click first suggestion
        await suggestions[0].click();
        
        // Check new values
        const addressVal = await page.$eval('#address', el => el.value);
        const stateVal = await page.$eval('#state', el => el.value);
        
        console.log(`Populated Address: ${addressVal}`);
        console.log(`Populated State/City: ${stateVal}`);
        
        if (addressVal && stateVal) {
             console.log("SUCCESS");
        } else {
             console.log("FAILED to populate fields");
        }
    } else {
        console.log("FAILED to find suggestions");
    }

  } catch (error) {
    console.error('Test failed:', error);
  } finally {
    if (browser) await browser.close();
  }
})();
