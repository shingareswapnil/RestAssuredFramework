package com.framework.listeners;

import com.framework.config.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;
import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * RetryAnalyzer - Retries failed tests up to the configured retry count.
 */
class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger log = LogManager.getLogger(RetryAnalyzer.class);
    private int retryCount = 0;
    private final int maxRetry = ConfigManager.getInstance().getInt("retry.count");

    @Override
    public boolean retry(ITestResult result) {
        if (!result.isSuccess() && retryCount < maxRetry) {
            retryCount++;
            log.warn("Retrying test '{}' | Attempt {}/{}", result.getName(), retryCount, maxRetry);
            return true;
        }
        return false;
    }
}

/**
 * RetryListener - Automatically applies RetryAnalyzer to all test methods via IAnnotationTransformer.
 */
public class RetryListener implements IAnnotationTransformer {

    @Override
    public void transform(ITestAnnotation annotation,
                          Class testClass,
                          Constructor testConstructor,
                          Method testMethod) {
        annotation.setRetryAnalyzer(RetryAnalyzer.class);
    }
}
