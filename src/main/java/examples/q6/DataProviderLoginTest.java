package examples.q6;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class DataProviderLoginTest {
    @DataProvider(name = "loginData")
    public Object[][] loginData() {
        return new Object[][] {
            {"validUser", "validPassword", true},
            {"lockedUser", "validPassword", false},
            {"unknownUser", "wrongPassword", false}
        };
    }

    @Test(dataProvider = "loginData")
    public void verifyLoginDataShape(String username, String password,
                                     boolean expectedSuccess) {
        // Replace this assertion with the actual page interaction and result check.
        Assert.assertNotNull(username);
        Assert.assertNotNull(password);
        Assert.assertTrue(username.length() > 0);
        System.out.printf("Dataset received for %s; expected success=%s%n",
                username, expectedSuccess);
    }
}
