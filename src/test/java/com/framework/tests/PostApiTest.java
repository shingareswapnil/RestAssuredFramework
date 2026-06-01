package com.framework.tests;

import com.framework.base.BaseTest;
import com.framework.utils.RequestBuilder;
import com.framework.utils.ResponseValidator;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.Map;

/**
 * PostApiTest - Tests for the /posts and /comments endpoints.
 * Uses reqres.in delayed response endpoint to test timeout handling.
 */
public class PostApiTest extends BaseTest {

    // =====================================================================
    //  Delayed Response (Timeout Simulation)
    // =====================================================================

    @Test(groups = {"smoke", "regression"},
          description = "Verify /users?delay=1 responds within acceptable time with status 200")
    public void testDelayedResponse() {
        step("Sending GET /users?delay=1 to simulate slow API");
        Response response = RequestBuilder.get("/users", Map.of("delay", 1));

        ResponseValidator.assertThat(response)
                .statusCode(200)
                .contentTypeJson()
                .bodyNotNull("data")
                .responseTimeLessThan(5000);

        int count = response.jsonPath().getList("data").size();
        step("Received " + count + " users in delayed response");
    }

    // =====================================================================
    //  Unknown Resources
    // =====================================================================

    @Test(groups = {"regression"},
          description = "Verify GET /unknown returns a list of resources with 200")
    public void testGetUnknownResources() {
        step("Sending GET /unknown");
        Response response = RequestBuilder.get("/unknown");

        ResponseValidator.assertThat(response)
                .statusCode(200)
                .contentTypeJson()
                .bodyNotNull("data")
                .bodyNotNull("total");
    }

    @Test(groups = {"regression"},
          description = "Verify GET /unknown/{id} returns a single resource")
    public void testGetSingleUnknownResource() {
        step("Sending GET /unknown/2");
        Response response = RequestBuilder.get("/unknown/2");

        ResponseValidator.assertThat(response)
                .statusCode(200)
                .contentTypeJson()
                .bodyContains("data.id", 2)
                .bodyNotNull("data.name")
                .bodyNotNull("data.color");
    }

    @Test(groups = {"regression"},
          description = "Verify GET /unknown/{id} returns 404 for non-existent resource")
    public void testGetNonExistentResource() {
        step("Sending GET /unknown/9999");
        Response response = RequestBuilder.get("/unknown/9999");

        ResponseValidator.assertThat(response)
                .statusCode(404);

        step("Confirmed 404 for non-existent resource");
    }

    // =====================================================================
    //  Response Structure Validation
    // =====================================================================

    @Test(groups = {"regression"},
          description = "Verify the support info is present in the response body")
    public void testSupportInfoInResponse() {
        step("Validating support info in /users response");
        Response response = RequestBuilder.get("/users", Map.of("page", 1));

        ResponseValidator.assertThat(response)
                .statusCode(200)
                .bodyNotNull("support")
                .bodyNotNull("support.url")
                .bodyNotNull("support.text");

        String supportUrl = response.jsonPath().getString("support.url");
        step("Support URL found: " + supportUrl);
    }

    @Test(groups = {"regression"},
          description = "Verify pagination metadata is correct in response")
    public void testPaginationMetadata() {
        step("Validating pagination fields in /users?page=1");
        Response response = RequestBuilder.get("/users", Map.of("page", 1));

        ResponseValidator.assertThat(response)
                .statusCode(200)
                .bodyContains("page", 1)
                .bodyNotNull("per_page")
                .bodyNotNull("total")
                .bodyNotNull("total_pages");

        int totalPages = response.jsonPath().getInt("total_pages");
        int perPage    = response.jsonPath().getInt("per_page");
        step("Pagination: " + perPage + " items per page, " + totalPages + " pages total");
    }
}
