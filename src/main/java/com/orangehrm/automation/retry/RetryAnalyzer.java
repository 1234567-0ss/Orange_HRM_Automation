package com.orangehrm.automation.retry;

import com.orangehrm.automation.configuration.ConfigManager;
import com.orangehrm.automation.logger.Log;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Re-runs a failed {@code @Test} up to {@code retry.count} times
 * (default {@link com.orangehrm.automation.constants.FrameworkConstants#DEFAULT_RETRY_COUNT})
 * before TestNG reports it as a final failure — absorbs one-off flakiness
 * (a slow AJAX call, a transient network blip) without masking a genuinely
 * broken test, since it still fails after the configured number of attempts.
 *
 * <p>Not attached to {@code @Test} methods by hand; {@link RetryAnnotationTransformer}
 * wires this analyzer onto every test automatically.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private int attempt = 0;

    @Override
    public boolean retry(ITestResult result) {
        int maxRetries = ConfigManager.getInstance().getRetryCount();
        if (attempt < maxRetries) {
            attempt++;
            Log.warn("Retrying test [{}] — attempt {}/{}", result.getName(), attempt, maxRetries);
            return true;
        }
        return false;
    }
}
