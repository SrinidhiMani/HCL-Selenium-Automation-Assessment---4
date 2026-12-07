package examples.q5;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class DynamicTableDemo {
    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.get("https://example.com/replace-with-banking-test-app");
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.id("transactions")));

            List<WebElement> rows = driver.findElements(
                    By.cssSelector("#transactions tbody tr"));
            int rowCount = rows.size();
            int columnCount = rows.isEmpty() ? 0 :
                    rows.get(0).findElements(By.tagName("td")).size();

            System.out.println("Rows: " + rowCount + ", columns: " + columnCount);

            WebElement target = driver.findElement(By.xpath(
                    "//table[@id='transactions']//tr[td[normalize-space()='C102']]"));
            List<WebElement> cells = target.findElements(By.tagName("td"));
            String amount = cells.get(3).getText();
            String status = cells.get(4).getText();

            System.out.println("Amount: " + amount + ", status: " + status);
            if (!"Success".equalsIgnoreCase(status.trim())) {
                throw new AssertionError("Expected Success but found: " + status);
            }
        } finally {
            driver.quit();
        }
    }
}
