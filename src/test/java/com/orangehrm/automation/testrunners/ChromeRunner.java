package com.orangehrm.automation.testrunners;

import com.orangehrm.automation.configuration.BrowserContext;
import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.ITestContext;
import org.testng.annotations.BeforeClass;

/**
 * One {@code <test>} block in {@code testng.xml} maps to one browser via this
 * class's {@code browser} parameter — {@code parallel="tests"} runs all three
 * Chrome/Firefox/Edge runners concurrently, each on its own thread.
 *
 * <p>{@link #setBrowser} runs in {@code @BeforeClass}, guaranteed by TestNG to
 * execute on this {@code <test>}'s thread before any scenario/hook in it, so
 * writing into {@link BrowserContext} here is race-free even though three of
 * these run at once in the same JVM. Reads the parameter directly off
 * {@code context.getCurrentXmlTest()} rather than via {@code @Parameters}
 * injection — under {@code parallel="tests"}, {@code @Parameters}-injected
 * values were observed resolving to the first {@code <test>}'s value for
 * every runner (a TestNG parameter-scoping quirk); reading straight from the
 * injected {@link ITestContext} is unambiguous per {@code <test>}.
 */
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.orangehrm.automation.stepdefinitions", "com.orangehrm.automation.hooks"},
        plugin = {"pretty"},
        monochrome = true
)
public class ChromeRunner extends AbstractTestNGCucumberTests {

    @BeforeClass(alwaysRun = true)
    public void setBrowser(ITestContext context) {
        String browser = context.getCurrentXmlTest().getParameter("browser");
        BrowserContext.set(browser != null ? browser : "chrome");
    }
}
