package com.framework.tests;

import com.framework.base.BaseTest;
import com.framework.utils.RequestBuilder;
import com.framework.utils.ResponseValidator;
import com.framework.utils.TestDataGenerator;
import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Map;

/**
 * UserApiTest - Tests for the /users endpoint (using reqres.in as demo API).
 *
 * Endpoint: https://reqres.in/api/users
 */
public class UserApiTest extends BaseTest {

    private static final String USERS_ENDPOINT  = "/users";
    private static final String USER_ENDPOINT   = "/users/{id}";

    // =====================================================================
    //  GET Tests
    // =====================================================================

    @Test(groups = {"smoke", "regression"},
          description = "Verify GET /users returns 200 with a list of users")
    public void testGetUsersList() {
        step("Sending GET /users?page=1");
        Response response = RequestBuilder.get(USERS_ENDPOINT,
                Map.of("page", 1));

        ResponseValidator.assertThat(response)
                .statusCode(200)
                .contentTypeJson()
                .bodyNotNull("data")
                .bodyNotNull("total")
                .responseTimeLessThan(3000);

        int total = response.jsonPath().getInt("total");
        step("Total users in system: " + total);
    }

    @Test(groups = {"smoke", "regression"},
          description = "Verify GET /users/{id} returns correct user details")
    public void testGetSingleUser() {
        step("Sending GET /users/2");
        Response response = RequestBuilder.get("/users/2");

        ResponseValidator.assertThat(response)
                .statusCode(200)
                .contentTypeJson()
                .bodyContains("data.id", 2)
                .bodyNotNull("data.email")
                .bodyNotNull("data.first_name")
                .responseTimeLessThan(3000);

        String email = response.jsonPath().getString("data.email");
        step("User email retrieved: " + email);
    }

    @Test(groups = {"regression"},
          description = "Verify GET /users/{id} returns 404 for non-existent user")
    public void testGetNonExistentUser() {
        step("Sending GET /users/9999 (non-existent)");
        Response response = RequestBuilder.get("/users/9999");

        ResponseValidator.assertThat(response)
                .statusCode(404)
                .responseTimeLessThan(3000);
    }

    @Test(groups = {"regression"},
          description = "Verify GET /users supports pagination",
          dataProvider = "pageNumbers")
    public void testGetUsersWithPagination(int page) {
        step("Sending GET /users?page=" + page);
        Response response = RequestBuilder.get(USERS_ENDPOINT, Map.of("page", page));

        ResponseValidator.assertThat(response)
                .statusCode(200)
                .bodyNotNull("data")
                .bodyContains("page", page);
    }

    // =====================================================================
    //  POST Tests
    // =====================================================================

    @Test(groups = {"smoke", "regression"},
          description = "Verify POST /users creates a new user and returns 201")
    public void testCreateUser() {
        Map<String, Object> payload = TestDataGenerator.generateUserPayload();
        step("Creating user: " + payload);

        Response response = RequestBuilder.post(USERS_ENDPOINT, payload);

        ResponseValidator.assertThat(response)
                .statusCode(201)
                .contentTypeJson()
                .bodyNotNull("id")
                .bodyNotNull("createdAt")
                .bodyContains("name", payload.get("name"))
                .bodyContains("job", payload.get("job"))
                .responseTimeLessThan(3000);

        String newUserId = response.jsonPath().getString("id");
        step("New user created with ID: " + newUserId);
    }

    // =====================================================================
    //  PUT Tests
    // =====================================================================

    @Test(groups = {"regression"},
          description = "Verify PUT /users/{id} fully updates a user and returns 200")
    public void testUpdateUserPut() {
        Map<String, Object> payload = TestDataGenerator.generateUpdateUserPayload();
        step("Full update (PUT) for user ID 2: " + payload);

        Response response = RequestBuilder.put("/users/2", payload);

        ResponseValidator.assertThat(response)
                .statusCode(200)
                .contentTypeJson()
                .bodyNotNull("updatedAt")
                .bodyContains("name", payload.get("name"));
    }

    // =====================================================================
    //  PATCH Tests
    // =====================================================================

    @Test(groups = {"regression"},
          description = "Verify PATCH /users/{id} partially updates a user and returns 200")
    public void testUpdateUserPatch() {
        Map<String, Object> payload = Map.of("job", "Senior " + TestDataGenerator.randomJobTitle());
        step("Partial update (PATCH) for user ID 2: " + payload);

        Response response = RequestBuilder.patch("/users/2", payload);

        ResponseValidator.assertThat(response)
                .statusCode(200)
                .contentTypeJson()
                .bodyNotNull("updatedAt");
    }

    // =====================================================================
    //  DELETE Tests
    // =====================================================================

    @Test(groups = {"regression"},
          description = "Verify DELETE /users/{id} returns 204 No Content")
    public void testDeleteUser() {
        step("Deleting user ID 2");
        Response response = RequestBuilder.delete("/users/2");

        ResponseValidator.assertThat(response)
                .statusCode(204)
                .responseTimeLessThan(3000);
    }

    // =====================================================================
    //  Data Providers
    // =====================================================================

    @DataProvider(name = "pageNumbers")
    public Object[][] pageNumbers() {
        return new Object[][]{{1}, {2}};
    }
}
