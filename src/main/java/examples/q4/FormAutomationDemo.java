package examples.q4;

import java.nio.file.Paths;
import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class FormAutomationDemo {
    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.get("https://example.com/replace-with-college-test-app");
            driver.findElement(By.id("studentName")).sendKeys("Arun");

            WebElement male = driver.findElement(By.id("male"));
            if (!male.isSelected()) male.click();

            new Select(driver.findElement(By.id("department")))
                    .selectByVisibleText("Computer Science");

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            WebElement skill = wait.until(ExpectedConditions
                    .elementToBeClickable(By.id("javaSkill")));
            if (!skill.isSelected()) skill.click();

            String file = Paths.get("test-data", "certificate.pdf")
                    .toAbsolutePath().toString();
            driver.findElement(By.cssSelector("input[type='file']")).sendKeys(file);

            driver.findElement(By.id("submit")).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.id("successMessage")));
        } finally {
            driver.quit();
        }
    }
}
