package examples.q8;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class FailureScreenshotListener implements ITestListener {
    @Override
    public void onTestFailure(ITestResult result) {
        Object instance = result.getInstance();
        try {
            // Adapt this method to your BaseTest/DriverFactory to obtain the active driver.
            WebDriver driver = (WebDriver) instance.getClass()
                    .getDeclaredField("driver").get(instance);

            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String safeName = result.getName().replaceAll("[^a-zA-Z0-9_-]", "_");
            Path folder = Path.of("screenshots");
            Files.createDirectories(folder);

            File source = ((TakesScreenshot) driver)
                    .getScreenshotAs(OutputType.FILE);
            Files.copy(source.toPath(),
                    folder.resolve(safeName + "_" + timestamp + ".png"));
            System.err.println("Test failed: " + result.getName()
                    + " | " + result.getThrowable());
        } catch (Exception e) {
            System.err.println("Could not capture failure screenshot: " + e);
        }
    }
}
