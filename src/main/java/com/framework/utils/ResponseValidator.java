package com.framework.utils;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;

/**
 * ResponseValidator - Provides chainable assertion methods for API responses.
 * Logs results to both Log4j and Extent Reports.
 */
public class ResponseValidator {

    private static final Logger log = LogManager.getLogger(ResponseValidator.class);
    private final Response response;
    private final ExtentTest test;

    public ResponseValidator(Response response) {
        this.response = response;
        this.test = ExtentReportManager.getTest();
    }

    public static ResponseValidator assertThat(Response response) {
        return new ResponseValidator(response);
    }

    // =====================================================================
    //  Status Code
    // =====================================================================

    public ResponseValidator statusCode(int expected) {
        int actual = response.getStatusCode();
        if (actual == expected) {
            log("✅ Status Code: " + actual, Status.PASS);
        } else {
            log("❌ Status Code | Expected: " + expected + " | Actual: " + actual, Status.FAIL);
            Assert.fail("Status code mismatch. Expected: " + expected + ", Actual: " + actual);
        }
        return this;
    }

    // =====================================================================
    //  Body Assertions
    // =====================================================================

    public ResponseValidator bodyContains(String key, Object expectedValue) {
        Object actualValue = response.jsonPath().get(key);
        if (expectedValue.equals(actualValue)) {
            log("✅ Field '" + key + "' = '" + actualValue + "'", Status.PASS);
        } else {
            log("❌ Field '" + key + "' | Expected: '" + expectedValue + "' | Actual: '" + actualValue + "'", Status.FAIL);
            Assert.fail("Field mismatch for '" + key + "'. Expected: " + expectedValue + ", Actual: " + actualValue);
        }
        return this;
    }

    public ResponseValidator bodyNotNull(String key) {
        Object value = response.jsonPath().get(key);
        if (value != null) {
            log("✅ Field '" + key + "' is not null. Value: " + value, Status.PASS);
        } else {
            log("❌ Field '" + key + "' is null", Status.FAIL);
            Assert.fail("Field '" + key + "' should not be null");
        }
        return this;
    }

    public ResponseValidator bodyNull(String key) {
        Object value = response.jsonPath().get(key);
        if (value == null) {
            log("✅ Field '" + key + "' is null as expected", Status.PASS);
        } else {
            log("❌ Field '" + key + "' expected null but was: " + value, Status.FAIL);
            Assert.fail("Field '" + key + "' should be null but was: " + value);
        }
        return this;
    }

    public ResponseValidator bodyContainsText(String text) {
        String body = response.getBody().asString();
        if (body.contains(text)) {
            log("✅ Response body contains: '" + text + "'", Status.PASS);
        } else {
            log("❌ Response body does NOT contain: '" + text + "'", Status.FAIL);
            Assert.fail("Response body does not contain: " + text);
        }
        return this;
    }

    // =====================================================================
    //  Response Time
    // =====================================================================

    public ResponseValidator responseTimeLessThan(long maxMillis) {
        long actualTime = response.getTime();
        if (actualTime <= maxMillis) {
            log("✅ Response time: " + actualTime + "ms (max: " + maxMillis + "ms)", Status.PASS);
        } else {
            log("⚠️ Response time: " + actualTime + "ms exceeded max: " + maxMillis + "ms", Status.WARNING);
        }
        return this;
    }

    // =====================================================================
    //  Header Assertions
    // =====================================================================

    public ResponseValidator headerExists(String headerName) {
        String headerValue = response.getHeader(headerName);
        if (headerValue != null) {
            log("✅ Header '" + headerName + "' = '" + headerValue + "'", Status.PASS);
        } else {
            log("❌ Header '" + headerName + "' not found", Status.FAIL);
            Assert.fail("Header '" + headerName + "' not found in response");
        }
        return this;
    }

    public ResponseValidator headerEquals(String headerName, String expectedValue) {
        String actualValue = response.getHeader(headerName);
        if (expectedValue.equals(actualValue)) {
            log("✅ Header '" + headerName + "' = '" + actualValue + "'", Status.PASS);
        } else {
            log("❌ Header '" + headerName + "' | Expected: '" + expectedValue + "' | Actual: '" + actualValue + "'", Status.FAIL);
            Assert.fail("Header mismatch for '" + headerName + "'");
        }
        return this;
    }

    // =====================================================================
    //  Content Type
    // =====================================================================

    public ResponseValidator contentTypeJson() {
        String contentType = response.getContentType();
        if (contentType != null && contentType.contains("application/json")) {
            log("✅ Content-Type is application/json", Status.PASS);
        } else {
            log("❌ Expected JSON content type but got: " + contentType, Status.FAIL);
            Assert.fail("Expected JSON content type but got: " + contentType);
        }
        return this;
    }

    // =====================================================================
    //  Extract Helpers
    // =====================================================================

    public String extractString(String jsonPath) {
        return response.jsonPath().getString(jsonPath);
    }

    public int extractInt(String jsonPath) {
        return response.jsonPath().getInt(jsonPath);
    }

    public Response getResponse() {
        return response;
    }

    // =====================================================================
    //  Logging
    // =====================================================================

    private void log(String message, Status status) {
        log.info(message);
        if (test != null) {
            test.log(status, message);
        }
    }
}
