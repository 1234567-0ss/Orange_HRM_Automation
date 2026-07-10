package com.orangehrm.automation.listeners;

import com.orangehrm.automation.logger.Log;
import org.testng.IExecutionListener;

/**
 * JVM-wide execution start/finish — fires exactly once regardless of how many
 * suites/XML files TestNG runs in this process, unlike {@link SuiteListener}
 * which fires once per suite. Reserved for global setup/teardown that must
 * not repeat per suite (e.g. a shared Grid session check, a one-time DB
 * migration for test data) once later phases need it.
 */
public class ExecutionListener implements IExecutionListener {

    @Override
    public void onExecutionStart() {
        Log.info(">>> TestNG execution starting");
    }

    @Override
    public void onExecutionFinish() {
        Log.info("<<< TestNG execution finished");
    }
}
