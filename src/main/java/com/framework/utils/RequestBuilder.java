package com.framework.utils;

import com.framework.config.ConfigManager;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.PrintStream;
import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * RequestBuilder - Fluent API builder for REST Assured HTTP requests.
 * Provides reusable request/response specifications.
 */
public class RequestBuilder {

    private static final Logger log = LogManager.getLogger(RequestBuilder.class);
    private static RequestSpecification baseRequestSpec;

    private RequestBuilder() {}

    /**
     * Initializes the base request specification (call once in @BeforeSuite).
     */
    public static void initBaseSpec() {
        ConfigManager config = ConfigManager.getInstance();

        baseRequestSpec = new RequestSpecBuilder()
                .setBaseUri(config.getBaseUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .setRelaxedHTTPSValidation()
                .addFilter(new RequestLoggingFilter(LogDetail.ALL))
                .addFilter(new ResponseLoggingFilter(LogDetail.ALL))
                .build();

        RestAssured.requestSpecification = baseRequestSpec;
        log.info("Base Request Specification initialized.");
    }

    public static ResponseSpecification getDefaultResponseSpec(int statusCode) {
        return new ResponseSpecBuilder()
                .expectStatusCode(statusCode)
                .expectContentType(ContentType.JSON)
                .build();
    }

    // =====================================================================
    //  HTTP Methods
    // =====================================================================

    public static Response get(String endpoint) {
        log.info("GET Request -> {}", endpoint);
        return given()
                .spec(baseRequestSpec)
                .when()
                .get(endpoint)
                .then()
                .extract().response();
    }

    public static Response get(String endpoint, Map<String, Object> queryParams) {
        log.info("GET Request -> {} | Params: {}", endpoint, queryParams);
        return given()
                .spec(baseRequestSpec)
                .queryParams(queryParams)
                .when()
                .get(endpoint)
                .then()
                .extract().response();
    }

    public static Response get(String endpoint, Map<String, Object> queryParams,
                               Map<String, String> headers) {
        return given()
                .spec(baseRequestSpec)
                .queryParams(queryParams)
                .headers(headers)
                .when()
                .get(endpoint)
                .then()
                .extract().response();
    }

    public static Response post(String endpoint, Object body) {
        log.info("POST Request -> {}", endpoint);
        return given()
                .spec(baseRequestSpec)
                .body(body)
                .when()
                .post(endpoint)
                .then()
                .extract().response();
    }

    public static Response post(String endpoint, Object body, Map<String, String> headers) {
        log.info("POST Request -> {} | Headers: {}", endpoint, headers);
        return given()
                .spec(baseRequestSpec)
                .headers(headers)
                .body(body)
                .when()
                .post(endpoint)
                .then()
                .extract().response();
    }

    public static Response put(String endpoint, Object body) {
        log.info("PUT Request -> {}", endpoint);
        return given()
                .spec(baseRequestSpec)
                .body(body)
                .when()
                .put(endpoint)
                .then()
                .extract().response();
    }

    public static Response patch(String endpoint, Object body) {
        log.info("PATCH Request -> {}", endpoint);
        return given()
                .spec(baseRequestSpec)
                .body(body)
                .when()
                .patch(endpoint)
                .then()
                .extract().response();
    }

    public static Response delete(String endpoint) {
        log.info("DELETE Request -> {}", endpoint);
        return given()
                .spec(baseRequestSpec)
                .when()
                .delete(endpoint)
                .then()
                .extract().response();
    }

    public static Response deleteWithBody(String endpoint, Object body) {
        log.info("DELETE with Body -> {}", endpoint);
        return given()
                .spec(baseRequestSpec)
                .body(body)
                .when()
                .delete(endpoint)
                .then()
                .extract().response();
    }

    // =====================================================================
    //  Authenticated Requests
    // =====================================================================

    public static Response getWithAuth(String endpoint, String token) {
        return given()
                .spec(baseRequestSpec)
                .header("Authorization", "Bearer " + token)
                .when()
                .get(endpoint)
                .then()
                .extract().response();
    }

    public static Response postWithAuth(String endpoint, Object body, String token) {
        return given()
                .spec(baseRequestSpec)
                .header("Authorization", "Bearer " + token)
                .body(body)
                .when()
                .post(endpoint)
                .then()
                .extract().response();
    }
}
