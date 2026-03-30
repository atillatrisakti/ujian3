package com.juaracoding.atillasilva;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class SauceDemoTest {
    WebDriver driver;

    @BeforeMethod
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(java.time.Duration.ofSeconds(10));
        driver.get("https://www.saucedemo.com/");
    }

    @Test(priority = 1)
    public void testLoginPositive() throws InterruptedException {
        driver.findElement(By.id("user-name")).sendKeys("standard_user");
        Thread.sleep(500);
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        Thread.sleep(500);
        driver.findElement(By.id("login-button")).click();
        Thread.sleep(2000);

        String expectedUrl = "https://www.saucedemo.com/inventory.html";
        Assert.assertEquals(driver.getCurrentUrl(), expectedUrl, "Login failed: URL does not match expected.");
    }

    @Test(priority = 2)
    public void testLoginNegative() throws InterruptedException {
        driver.findElement(By.id("user-name")).sendKeys("invalid_user");
        Thread.sleep(500);
        driver.findElement(By.id("password")).sendKeys("invalid_password");
        Thread.sleep(500);
        driver.findElement(By.id("login-button")).click();
        Thread.sleep(2000);

         WebElement errorMsg = driver.findElement(By.cssSelector("h3[data-test='error']"));
        Assert.assertTrue(errorMsg.isDisplayed(), "Error message is not displayed!");
        Assert.assertTrue(errorMsg.getText().contains("Epic sadface: Username and password do not match"), "Error message text does not match expected.");
    }

    @Test(priority = 3)
    public void testAddToCart() throws InterruptedException {
        performLogin("standard_user", "secret_sauce");
        Thread.sleep(1000);

        WebElement addToCartBtn = driver.findElement(By.id("add-to-cart-sauce-labs-backpack"));
        addToCartBtn.click();
        Thread.sleep(1000);
        WebElement removeBtn = driver.findElement(By.id("remove-sauce-labs-backpack"));
        Assert.assertTrue(removeBtn.isDisplayed(), "Remove button is not displayed!");
        WebElement cartBadge = driver.findElement(By.className("shopping_cart_badge"));
        Assert.assertEquals(cartBadge.getText(), "1", "Cart badge does not show correct item count!");
    }

    @Test(priority = 4)
    public void testRemoveFromCart() throws InterruptedException {
        performLogin("standard_user", "secret_sauce");
        Thread.sleep(1000);

        WebElement addToCartBtn = driver.findElement(By.id("add-to-cart-sauce-labs-backpack"));
        addToCartBtn.click();
        Thread.sleep(1000);

        WebElement removeBtn = driver.findElement(By.id("remove-sauce-labs-backpack"));
        removeBtn.click();
        Thread.sleep(1000);

        addToCartBtn = driver.findElement(By.id("add-to-cart-sauce-labs-backpack"));
        Assert.assertTrue(addToCartBtn.isDisplayed(), "Add to Cart button is not displayed!");
    }

    @Test(priority = 5)
    public void testCheckoutProcess() throws InterruptedException {
        performLogin("standard_user", "secret_sauce");
        Thread.sleep(1000);

        performCheckout();

        driver.findElement(By.id("first-name")).sendKeys("Atilla");
        Thread.sleep(500);
        driver.findElement(By.id("last-name")).sendKeys("Silva");
        Thread.sleep(500);
        driver.findElement(By.id("postal-code")).sendKeys("12345");
        Thread.sleep(500);

        driver.findElement(By.id("continue")).click();
        Thread.sleep(1000);

        WebElement finishBtn = driver.findElement(By.id("finish"));
        finishBtn.click();

        WebElement homeBtn = driver.findElement(By.id("back-to-products"));
        Assert.assertTrue(homeBtn.isDisplayed(), "Back to Products button is not displayed!");
    }

    @Test(priority = 6)
    public void testCheckoutWithoutInfo() throws InterruptedException {
        performLogin("standard_user", "secret_sauce");
        Thread.sleep(1000);

        performCheckout();

        driver.findElement(By.id("continue")).click();
        Thread.sleep(1000);

        WebElement errorMsg = driver.findElement(By.cssSelector("h3[data-test='error']"));
        Assert.assertTrue(errorMsg.isDisplayed(), "Error message is not displayed!");
        Assert.assertTrue(errorMsg.getText().contains("Error: First Name is required"), "Error message text does not match expected.");
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    private void performLogin(String username, String password) throws InterruptedException {
        driver.findElement(By.id("user-name")).sendKeys(username);
        Thread.sleep(500);
        driver.findElement(By.id("password")).sendKeys(password);
        Thread.sleep(500);
        driver.findElement(By.id("login-button")).click();
        Thread.sleep(2000);
    }

    private void performCheckout()throws InterruptedException {
        driver.findElement(By.id("add-to-cart-sauce-labs-backpack")).click();
        Thread.sleep(500);
        driver.findElement(By.className("shopping_cart_link")).click();
        Thread.sleep(1000);

        driver.findElement(By.id("checkout")).click();
        Thread.sleep(1000);
    }
}
