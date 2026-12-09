package parallelTest;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;

public class SeleniumTest {

    private static final String SITE =
            "https://anupdamoda.github.io/AceOnlineShoePortal/index.html";

    // Отдельный драйвер на каждый поток: безопасно для параллельного запуска
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    @BeforeMethod
    @Parameters("browserType")
    public void setUp(String browser) throws MalformedURLException {
        String hubUrl = System.getProperty("hub.url", "http://localhost:4444");
        URL url = java.net.URI.create(hubUrl).toURL();

        WebDriver driver;
        if (browser.equalsIgnoreCase("chrome")) {
            driver = new RemoteWebDriver(url, new ChromeOptions());
        } else if (browser.equalsIgnoreCase("firefox")) {
            driver = new RemoteWebDriver(url, new FirefoxOptions());
        } else if (browser.equalsIgnoreCase("edge")) {
            driver = new RemoteWebDriver(url, new EdgeOptions());
        } else {
            throw new IllegalArgumentException("Invalid browser type: " + browser);
        }
        DRIVER.set(driver);
    }

    @Test
    public void seleniumCrossBrowserTest() {
        WebDriver driver = DRIVER.get();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        driver.get(SITE);

        // Чекбокс гамбургер-меню невидим (opacity: 0), поэтому ждём только
        // присутствия в DOM, а не видимости
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//*[@id='menuToggle']/input"))).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[@id='menu']/a[2]/li"))).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("usr"))).sendKeys("sa");
        driver.findElement(By.id("pwd")).sendKeys("sa");
        driver.findElement(By.xpath("//*[@id='second_form']/input")).click();

        WebElement shoeType = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("ShoeType")));
        shoeType.click();

        Assert.assertEquals(shoeType.getText(), "Formal Shoes");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            return;
        }
        try {
            if (result.getStatus() == ITestResult.FAILURE) {
                saveScreenshot(driver);
            }
        } finally {
            driver.quit();
            DRIVER.remove();
        }
    }

    private void saveScreenshot(WebDriver driver) {
        try {
            String browser = ((RemoteWebDriver) driver).getCapabilities().getBrowserName();
            Path dir = Paths.get("target", "screenshots");
            Files.createDirectories(dir);
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Files.write(dir.resolve(browser + ".png"), png);
        } catch (IOException | RuntimeException e) {
            System.err.println("Could not save screenshot: " + e.getMessage());
        }
    }
}