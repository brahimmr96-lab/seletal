package org.seletal.selenium.steps;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import org.seletal.selenium.support.TestContext;

public class BrowserHooks {
    private final TestContext context;

    public BrowserHooks(TestContext context) {
        this.context = context;
    }

    @Before
    public void startBrowser() {
        context.startBrowser();
    }

    @After
    public void stopBrowser() {
        context.stopBrowser();
    }
}
