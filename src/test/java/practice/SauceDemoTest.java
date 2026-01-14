// File: src/test/java/practice/SauceDemoTest.java

package practice;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Practice tests for SauceDemo website
 * Website: https://www.saucedemo.com
 *
 * Valid credentials:
 * - Username: standard_user
 * - Password: secret_sauce
 */
public class SauceDemoTest {

    private WebDriver driver;
    private WebDriverWait wait;

    // Page URL
    private static final String BASE_URL = "https://www.saucedemo.com";

    // Valid credentials
    private static final String VALID_USERNAME = "standard_user";
    private static final String VALID_PASSWORD = "secret_sauce";

    @BeforeEach
    public void setup() {
        // Configure Chrome options to disable notifications and popups
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--incognito");

        // Initialize Chrome driver with options
        driver = new ChromeDriver(options);

        // Set implicit wait
        //driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        // Initialize explicit wait
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Maximize window (optional)
        driver.manage().window().maximize();
    }

    @AfterEach
    public void tearDown() {
        // Close browser after each test
        if (driver != null) {
            driver.quit();
        }
    }

    // ============= TEST CASES =============

    @Test
    @DisplayName("Test 1: Successful Login")
    public void testSuccessfulLogin() {
        // Navigate to the website
        driver.get(BASE_URL);

        // Find username field and enter text
        WebElement usernameField = driver.findElement(By.id("user-name"));
        usernameField.sendKeys(VALID_USERNAME);

        // Find password field and enter text
        WebElement passwordField = driver.findElement(By.id("password"));
        passwordField.sendKeys(VALID_PASSWORD);

        // Click login button
        WebElement loginButton = driver.findElement(By.id("login-button"));
        loginButton.click();

        // Wait for inventory page to load
        wait.until(ExpectedConditions.urlContains("inventory.html"));

        // Verify we're on the products page
        String currentUrl = driver.getCurrentUrl();
        assertTrue(currentUrl.contains("inventory.html"),
                "Should be redirected to inventory page");

        // Verify products are displayed
        WebElement inventoryContainer = driver.findElement(By.id("inventory_container"));
        assertTrue(inventoryContainer.isDisplayed(),
                "Inventory container should be visible");
    }

    @Test
    @DisplayName("Test 2: Login with Invalid Credentials")
    public void testInvalidLogin() {
        driver.get(BASE_URL);

        // Enter invalid credentials
        driver.findElement(By.id("user-name")).sendKeys("invalid_user");
        driver.findElement(By.id("password")).sendKeys("wrong_password");
        driver.findElement(By.id("login-button")).click();

        // Wait for error message
        WebElement errorMessage = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("[data-test='error']")
                )
        );

        // Verify error message is displayed
        assertTrue(errorMessage.isDisplayed(), "Error message should be displayed");

        // Verify error message text
        String errorText = errorMessage.getText();
        assertTrue(errorText.contains("Username and password do not match"),
                "Error message should mention incorrect credentials");
    }

    @Test
    @DisplayName("Test 3: Add Item to Cart")
    public void testAddItemToCart() {
        // Login first
        login(VALID_USERNAME, VALID_PASSWORD);

        // Verify cart badge doesn't exist initially (cart is empty)
        List<WebElement> initialBadges = driver.findElements(By.className("shopping_cart_badge"));
        assertTrue(initialBadges.isEmpty(), "Cart badge should not exist when cart is empty");

        // Click "Add to cart" for first item
        WebElement addToCartButton = driver.findElement(
                By.cssSelector("[data-test='add-to-cart-sauce-labs-backpack']")
        );
        addToCartButton.click();

        // Wait for cart badge to appear with count "1"
        WebElement cartBadge = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.className("shopping_cart_badge"))
        );

        // Verify cart count is 1
        String cartCount = cartBadge.getText();
        assertEquals("1", cartCount, "Cart should have 1 item");

        // Verify button text changed to "Remove"
        WebElement removeButton = driver.findElement(
                By.cssSelector("[data-test='remove-sauce-labs-backpack']")
        );
        assertTrue(removeButton.isDisplayed(),
                "Remove button should be displayed after adding item");
    }

    @Test
    @DisplayName("Test 4: Remove Item from Cart")
    public void testRemoveItemFromCart() {
        login(VALID_USERNAME, VALID_PASSWORD);

        // Add item first
        driver.findElement(By.cssSelector("[data-test='add-to-cart-sauce-labs-backpack']"))
                .click();

        // Wait for cart to update
        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.className("shopping_cart_badge"), "1"
        ));

        // Click remove button
        driver.findElement(By.cssSelector("[data-test='remove-sauce-labs-backpack']"))
                .click();

        // Verify cart badge is gone (or shows 0)
        List<WebElement> cartBadges = driver.findElements(By.className("shopping_cart_badge"));
        assertTrue(cartBadges.isEmpty(), "Cart badge should disappear when cart is empty");

        // Verify button changed back to "Add to cart"
        WebElement addButton = driver.findElement(
                By.cssSelector("[data-test='add-to-cart-sauce-labs-backpack']")
        );
        assertTrue(addButton.isDisplayed(), "Add to cart button should be displayed");
    }

    @Test
    @DisplayName("Test 5: Count All Products")
    public void testProductCount() {
        login(VALID_USERNAME, VALID_PASSWORD);

        // Find all inventory items
        List<WebElement> products = driver.findElements(By.className("inventory_item"));

        // Verify there are 6 products
        assertEquals(6, products.size(), "Should have 6 products on the page");

        // Verify each product has a name
        for (WebElement product : products) {
            WebElement productName = product.findElement(By.className("inventory_item_name"));
            String name = productName.getText();
            assertFalse(name.isEmpty(), "Product name should not be empty");
        }
    }

    @Test
    @DisplayName("Test 6: Verify Product Details")
    public void testProductDetails() {
        login(VALID_USERNAME, VALID_PASSWORD);

        // Click on first product name to go to details page
        driver.findElement(By.id("item_4_title_link")).click();

        // Wait for details page to load
        wait.until(ExpectedConditions.urlContains("inventory-item.html"));

        // Verify product name is displayed
        WebElement productName = driver.findElement(
                By.className("inventory_details_name")
        );
        assertEquals("Sauce Labs Backpack", productName.getText(),
                "Product name should match");

        // Verify price is displayed
        WebElement price = driver.findElement(By.className("inventory_details_price"));
        assertTrue(price.getText().contains("$"), "Price should contain dollar sign");

        // Verify back button works
        driver.findElement(By.id("back-to-products")).click();
        wait.until(ExpectedConditions.urlContains("inventory.html"));
        assertTrue(driver.getCurrentUrl().contains("inventory.html"),
                "Should return to inventory page");
    }

    @Test
    @DisplayName("Test 7: Complete Checkout Process")
    public void testCompleteCheckout() {
        login(VALID_USERNAME, VALID_PASSWORD);

        // Add item to cart
        driver.findElement(By.cssSelector("[data-test='add-to-cart-sauce-labs-backpack']"))
                .click();

        // Go to cart
        driver.findElement(By.className("shopping_cart_link")).click();
        wait.until(ExpectedConditions.urlContains("cart.html"));

        // Click checkout
        driver.findElement(By.id("checkout")).click();

        // Fill in checkout information
        driver.findElement(By.id("first-name")).sendKeys("John");
        driver.findElement(By.id("last-name")).sendKeys("Doe");
        driver.findElement(By.id("postal-code")).sendKeys("12345");

        // Continue to overview
        driver.findElement(By.id("continue")).click();

        // Verify we're on checkout overview
        wait.until(ExpectedConditions.urlContains("checkout-step-two.html"));

        // Complete purchase
        driver.findElement(By.id("finish")).click();

        // Verify success message
        WebElement successMessage = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.className("complete-header")
                )
        );
        assertEquals("Thank you for your order!", successMessage.getText(),
                "Should show success message");
    }

    @Test
    @DisplayName("Test 8: Logout Functionality")
    public void testLogout() {
        login(VALID_USERNAME, VALID_PASSWORD);

        // Open burger menu
        driver.findElement(By.id("react-burger-menu-btn")).click();

        // Wait for menu to appear and be clickable
        WebElement logoutLink = wait.until(
                ExpectedConditions.elementToBeClickable(By.id("logout_sidebar_link"))
        );

        // Click logout
        logoutLink.click();

        // Wait for login button to appear (more reliable than URL check)
        WebElement loginButton = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("login-button"))
        );

        // Verify we're back on login page
        String currentUrl = driver.getCurrentUrl();
        assertTrue(currentUrl.equals(BASE_URL + "/") || currentUrl.equals(BASE_URL),
                "Should be redirected to login page");

        // Verify login button is visible
        assertTrue(loginButton.isDisplayed(), "Login button should be visible");
    }

    // ============= HELPER METHODS =============

    /**
     * Helper method to login - reduces code duplication
     */
    private void login(String username, String password) {
        driver.get(BASE_URL);
        driver.findElement(By.id("user-name")).sendKeys(username);
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.id("login-button")).click();
        wait.until(ExpectedConditions.urlContains("inventory.html"));
    }
}