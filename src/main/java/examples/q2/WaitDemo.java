package examples.q2;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class WaitDemo {
    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.get("https://example.com/replace-with-banking-test-app");
            driver.findElement(By.id("login")).click();

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            String balance = wait.until(ExpectedConditions
                    .visibilityOfElementLocated(By.id("accountBalance"))).getText();

            System.out.println("Account balance: " + balance);
        } finally {
            driver.quit();
        }
    }
}
