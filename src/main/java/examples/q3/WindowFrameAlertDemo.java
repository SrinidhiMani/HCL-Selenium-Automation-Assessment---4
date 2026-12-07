package examples.q3;

import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class WindowFrameAlertDemo {
    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.get("https://example.com/replace-with-insurance-test-app");
            String parent = driver.getWindowHandle();

            driver.findElement(By.id("policyDetails")).click();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(ExpectedConditions.numberOfWindowsToBe(2));

            for (String handle : driver.getWindowHandles()) {
                if (!handle.equals(parent)) {
                    driver.switchTo().window(handle);
                    break;
                }
            }

            driver.switchTo().frame(driver.findElement(By.id("customerFrame")));
            String customer = driver.findElement(By.id("customerName")).getText();
            System.out.println("Customer: " + customer);

            driver.switchTo().defaultContent();
            driver.findElement(By.id("deletePolicy")).click();
            wait.until(ExpectedConditions.alertIsPresent()).accept();

            driver.switchTo().window(parent);
        } finally {
            driver.quit();
        }
    }
}
