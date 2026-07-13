package com.orangehrm.automation.testrunners;

import com.orangehrm.automation.configuration.BrowserContext;
import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.ITestContext;
import org.testng.annotations.BeforeClass;

/** See {@link ChromeRunner} — identical wiring, Firefox's {@code <test>} block in testng.xml. */
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.orangehrm.automation.stepdefinitions", "com.orangehrm.automation.hooks"},
        plugin = {"pretty"},
        monochrome = true
)
public class FirefoxRunner extends AbstractTestNGCucumberTests {

    @BeforeClass(alwaysRun = true)
    public void setBrowser(ITestContext context) {
        String browser = context.getCurrentXmlTest().getParameter("browser");
        BrowserContext.set(browser != null ? browser : "firefox");
    }
}
