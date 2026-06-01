package com.framework.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.framework.config.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ExtentReportManager - Manages Extent Reports lifecycle.
 * Thread-safe using ThreadLocal for parallel test execution.
 */
public class ExtentReportManager {

    private static final Logger log = LogManager.getLogger(ExtentReportManager.class);
    private static ExtentReports extentReports;
    private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    private ExtentReportManager() {}

    /**
     * Initializes and returns the ExtentReports instance (singleton).
     */
    public static synchronized ExtentReports getInstance() {
        if (extentReports == null) {
            extentReports = createExtentReports();
        }
        return extentReports;
    }

    private static ExtentReports createExtentReports() {
        ConfigManager config = ConfigManager.getInstance();

        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        String reportPath = "reports/ExtentReport_" + timestamp + ".html";

        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
        sparkReporter.config().setTheme(Theme.DARK);
        sparkReporter.config().setDocumentTitle(config.get("report.title", "API Automation Report"));
        sparkReporter.config().setReportName(config.get("report.name", "API Test Suite"));
        sparkReporter.config().setEncoding("UTF-8");
        sparkReporter.config().setCss(getCustomCss());

        ExtentReports reports = new ExtentReports();
        reports.attachReporter(sparkReporter);
        reports.setSystemInfo("Environment", config.get("env", "qa"));
        reports.setSystemInfo("Base URL", config.getBaseUrl());
        reports.setSystemInfo("OS", System.getProperty("os.name"));
        reports.setSystemInfo("Java Version", System.getProperty("java.version"));
        reports.setSystemInfo("Executed By", System.getProperty("user.name"));

        log.info("Extent Report initialized at: {}", reportPath);
        return reports;
    }

    public static void setTest(ExtentTest test) {
        extentTest.set(test);
    }

    public static ExtentTest getTest() {
        return extentTest.get();
    }

    public static void removeTest() {
        extentTest.remove();
    }

    public static synchronized void flush() {
        if (extentReports != null) {
            extentReports.flush();
            log.info("Extent Report flushed successfully.");
        }
    }

    private static String getCustomCss() {
        return ".brand-logo { display: none; } " +
               ".report-name { font-size: 1.5em; font-weight: bold; } " +
               ".badge-primary { background-color: #0d6efd; }";
    }
}
