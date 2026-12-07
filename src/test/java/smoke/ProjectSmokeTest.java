package smoke;

import org.testng.Assert;
import org.testng.annotations.Test;

public class ProjectSmokeTest {
    @Test
    public void projectAndTestNgAreConfigured() {
        Assert.assertTrue(true, "Maven and TestNG smoke test should pass");
    }
}
