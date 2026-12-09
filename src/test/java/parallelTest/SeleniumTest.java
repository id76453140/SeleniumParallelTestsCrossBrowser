package parallelTest;

import java.net.URL;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.Assert;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;
// import com.beust.jcommander.Parameter;
import org.openqa.selenium.By;
// import org.openqa.selenium.chrome.ChromeOptions;
import java.net.MalformedURLException;

import org.testng.annotations.AfterTest;


public class SeleniumTest {

    WebDriver driver;
    @BeforeTest
    @Parameters("browserType")

    // public static void setUp(String browser){
    
    public void setUp(String browser) throws MalformedURLException{
        DesiredCapabilities capabilities = new DesiredCapabilities();

        if(browser.equalsIgnoreCase("chrome")) {
            capabilities.setBrowserName("chrome");
        } else if (browser.equalsIgnoreCase("firefox")) {
            capabilities.setBrowserName("firefox");
        } else if (browser.equalsIgnoreCase("edge")) {
            capabilities.setBrowserName("edge");
        } else {
            throw new IllegalArgumentException("Invalid browser type: " + browser);
        }

        driver = new RemoteWebDriver(new URL("http://localhost:4444/wd/hub"), capabilities);
    }

    @Test 
    public void SeleniumCrossBrowserTest() {
        driver.get("https://www.google.com");
        String title = driver.getTitle();
        System.out.println("Page title is: " + title);
        // Assert.assertEquals(title, "Google");

        driver.get("https://anupdamoda.github.io/AceOnlineShoePortal/index.html#");

        driver.findElement(By.xpath("//*[@id='menuToggle']/input")).click();

        // Thread.sleep(15000);

        driver.findElement(By.xpath("//*[@id='menu']/a[2]/li")).click();

        driver.findElement(By.xpath("//*[@id='usr']")).sendKeys("sa");
        driver.findElement(By.xpath("//*[@id='pwd']")).sendKeys("sa");

        driver.findElement(By.xpath("//*[@id='second_form']/input")).click();

        WebElement webElement =
                driver.findElement(By.xpath("//*[@id='ShoeType']"));

        webElement.click();

        // Assert.assertEquals("Formal Shoes", webElement.getText());
        Assert.assertEquals(webElement.getText(), "Formal Shoes");

        // webdriver.close();
    }
        // private WebDriver getDriver() {
        // return driver.get();

// }



@AfterTest
public void tearDown() {
    if (driver != null) {
        driver.quit();
    }
}
}
