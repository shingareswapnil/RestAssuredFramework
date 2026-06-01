package com.framework.base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.framework.utils.ExtentReportManager;
import com.framework.utils.RequestBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestResult;
import org.testng.annotations.*;

/**
 * BaseTest - Parent class for all test classes.
 * Manages framework lifecycle: setup, teardown, and reporting.
 */
public class BaseTest {

    protected static final Logger log = LogManager.getLogger(BaseTest.class);
    protected static ExtentReports extent;

    // =====================================================================
    //  Suite Level
    // =====================================================================

    @BeforeSuite(alwaysRun = true)
    public void suiteSetup() {
        log.info("========== TEST SUITE STARTING ==========");
        extent = ExtentReportManager.getInstance();
        RequestBuilder.initBaseSpec();
    }

    @AfterSuite(alwaysRun = true)
    public void suiteTearDown() {
        log.info("========== TEST SUITE COMPLETED ==========");
        ExtentReportManager.flush();
    }

    // =====================================================================
    //  Test Level
    // =====================================================================

    @BeforeMethod(alwaysRun = true)
    public void testSetup(java.lang.reflect.Method method) {
        String testName = method.getName();
        String className = this.getClass().getSimpleName();

        ExtentTest test = extent.createTest(
                className + " :: " + testName,
                getTestDescription(method)
        );
        ExtentReportManager.setTest(test);
        log.info("------ Test Started: {} ------", testName);
    }

    @AfterMethod(alwaysRun = true)
    public void testTearDown(ITestResult result) {
        ExtentTest test = ExtentReportManager.getTest();
        String testName = result.getName();

        switch (result.getStatus()) {
            case ITestResult.SUCCESS:
                test.log(Status.PASS, "✅ Test PASSED: " + testName);
                log.info("PASSED: {}", testName);
                break;

            case ITestResult.FAILURE:
                test.log(Status.FAIL, "❌ Test FAILED: " + testName);
                if (result.getThrowable() != null) {
                    test.log(Status.FAIL, result.getThrowable().getMessage());
                    test.fail(result.getThrowable());
                }
                log.error("FAILED: {} | Reason: {}", testName, result.getThrowable());
                break;

            case ITestResult.SKIP:
                test.log(Status.SKIP, "⏭️ Test SKIPPED: " + testName);
                if (result.getThrowable() != null) {
                    test.log(Status.SKIP, result.getThrowable().getMessage());
                }
                log.warn("SKIPPED: {}", testName);
                break;

            default:
                break;
        }

        ExtentReportManager.removeTest();
        log.info("------ Test Ended: {} ------", testName);
    }

    // =====================================================================
    //  Helpers
    // =====================================================================

    /**
     * Logs an info step to both logger and Extent Report.
     */
    protected void step(String message) {
        log.info(message);
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) {
            test.log(Status.INFO, message);
        }
    }

    private String getTestDescription(java.lang.reflect.Method method) {
        Test annotation = method.getAnnotation(Test.class);
        if (annotation != null && !annotation.description().isEmpty()) {
            return annotation.description();
        }
        return "No description provided";
    }
}
