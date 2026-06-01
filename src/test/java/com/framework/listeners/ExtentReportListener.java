package com.framework.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.framework.utils.ExtentReportManager;
import com.framework.utils.RequestBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.*;

/**
 * ExtentReportListener - TestNG ISuiteListener + ITestListener implementation.
 * Automatically hooks into TestNG lifecycle for reporting without modifying test classes.
 */
public class ExtentReportListener implements ISuiteListener, ITestListener {

    private static final Logger log = LogManager.getLogger(ExtentReportListener.class);
    private static ExtentReports extent;

    // =====================================================================
    //  Suite Lifecycle
    // =====================================================================

    @Override
    public void onStart(ISuite suite) {
        log.info("===== Suite Started: {} =====", suite.getName());
        extent = ExtentReportManager.getInstance();
        RequestBuilder.initBaseSpec();
    }

    @Override
    public void onFinish(ISuite suite) {
        log.info("===== Suite Finished: {} =====", suite.getName());
        ExtentReportManager.flush();
    }

    // =====================================================================
    //  Test Lifecycle
    // =====================================================================

    @Override
    public void onTestStart(ITestResult result) {
        String testName   = result.getMethod().getMethodName();
        String className  = result.getTestClass().getRealClass().getSimpleName();
        String description = result.getMethod().getDescription();

        ExtentTest test = extent.createTest(
                className + " :: " + testName,
                (description != null && !description.isEmpty()) ? description : "No description"
        );

        // Assign category tags from TestNG groups
        for (String group : result.getMethod().getGroups()) {
            test.assignCategory(group);
        }

        ExtentReportManager.setTest(test);
        log.info("Test Started: {}", testName);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) {
            test.log(Status.PASS, "✅ PASSED: " + result.getName());
        }
        log.info("PASSED: {}", result.getName());
        ExtentReportManager.removeTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) {
            test.log(Status.FAIL, "❌ FAILED: " + result.getName());
            if (result.getThrowable() != null) {
                test.fail(result.getThrowable());
            }
        }
        log.error("FAILED: {} | {}", result.getName(), result.getThrowable());
        ExtentReportManager.removeTest();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = ExtentReportManager.getTest();
        if (test == null) {
            // Test was skipped before onTestStart was called
            test = extent.createTest(result.getMethod().getMethodName());
            ExtentReportManager.setTest(test);
        }
        test.log(Status.SKIP, "⏭️ SKIPPED: " + result.getName());
        if (result.getThrowable() != null) {
            test.log(Status.SKIP, result.getThrowable().getMessage());
        }
        log.warn("SKIPPED: {}", result.getName());
        ExtentReportManager.removeTest();
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) {
            test.log(Status.WARNING, "⚠️ FAILED WITHIN SUCCESS %: " + result.getName());
        }
    }
}
