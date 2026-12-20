import org.example.pages.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SauceDemoTests {

    private WebDriver driver;

    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.get("https://www.saucedemo.com");
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    public void testFullPurchaseFlow() {
        // 1. התחברות עם משתמש תקין
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("standard_user", "secret_sauce");

        // 2. בחירת 2 מוצרים ואימות המספר על העגלה
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.addProductByName("Sauce Labs Backpack");
        productsPage.addProductByName("Sauce Labs Bike Light");
        assertEquals(2, productsPage.getCartItemsCount(), "מספר המוצרים בעגלה צריך להיות 2");

        // 3. מעבר לעגלה, אימות שיש 2 פריטים ומעבר לתשלום
        productsPage.goToCart();
        CartPage cartPage = new CartPage(driver);
        assertEquals(2, cartPage.getNumberOfItemsInCart(), "צריכים להופיע 2 פריטים בעגלה");
        cartPage.clickCheckout();

        // 4. מילוי פרטי תשלום
        CheckoutInfoPage checkoutInfoPage = new CheckoutInfoPage(driver);
        checkoutInfoPage.fillCheckoutDetails("Israel", "Israeli", "12345");

        // 5. סיכום קנייה ולחיצה על Finish
        CheckoutOverviewPage overviewPage = new CheckoutOverviewPage(driver);
        overviewPage.clickFinish();

        // 6. אימות הגעה לדף הסיום ולחיצה על כפתור חזרה
        CheckoutCompletePage completePage = new CheckoutCompletePage(driver);
        assertEquals("Thank you for your order!", completePage.getCompletionMessage(), "הודעת הסיום אינה תקינה");
        completePage.clickBackHome();
    }

    @Test
    public void testLockedOutUserLogin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("locked_out_user", "secret_sauce");

        String actualError = loginPage.getErrorMessage();
        assertTrue(actualError.contains("Sorry, this user has been locked out."),
                "הודעת השגיאה למשתמש נעול לא הופיעה כמצופה");
    }
}
