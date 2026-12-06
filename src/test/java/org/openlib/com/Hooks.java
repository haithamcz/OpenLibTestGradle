package org.openlib.com;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/**
 * Starts a fresh browser before each scenario, attaches a screenshot to the report at the end
 * (for passed and failed scenarios) and always closes the browser.
 */
public class Hooks {

    private final TestContext context;

    public Hooks(TestContext context) {
        this.context = context;
    }

    @Before
    public void startBrowser() {
        context.startBrowser();
    }

    @After
    public void attachScreenshotAndQuit(Scenario scenario) {
        try {
            WebDriver driver = context.driver();
            if (driver instanceof TakesScreenshot camera) {
                byte[] screenshot = camera.getScreenshotAs(OutputType.BYTES);
                scenario.attach(screenshot, "image/png", scenario.getName());
            }
            scenario.log("Scenario finished with status " + scenario.getStatus());
        } finally {
            context.quitBrowser();
        }
    }
}
