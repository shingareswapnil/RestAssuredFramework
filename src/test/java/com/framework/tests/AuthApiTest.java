package com.framework.tests;

import com.framework.base.BaseTest;
import com.framework.utils.RequestBuilder;
import com.framework.utils.ResponseValidator;
import com.framework.utils.TestDataGenerator;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.Map;

/**
 * AuthApiTest - Tests for the /login and /register endpoints.
 */
public class AuthApiTest extends BaseTest {

    private static final String LOGIN_ENDPOINT    = "/login";
    private static final String REGISTER_ENDPOINT = "/register";

    // =====================================================================
    //  Login Tests
    // =====================================================================

    @Test(groups = {"smoke", "regression"},
          description = "Verify POST /login with valid credentials returns token")
    public void testSuccessfulLogin() {
        Map<String, String> payload = TestDataGenerator.generateLoginPayload(
                "eve.holt@reqres.in", "cityslicka"
        );
        step("Sending POST /login with: " + payload.get("email"));

        Response response = RequestBuilder.post(LOGIN_ENDPOINT, payload);

        ResponseValidator.assertThat(response)
                .statusCode(200)
                .contentTypeJson()
                .bodyNotNull("token")
                .responseTimeLessThan(3000);

        String token = response.jsonPath().getString("token");
        step("Login successful. Token received: " + token);
    }

    @Test(groups = {"regression"},
          description = "Verify POST /login without password returns 400 with error message")
    public void testLoginMissingPassword() {
        Map<String, String> payload = Map.of("email", "peter@klaven");
        step("Sending POST /login with missing password");

        Response response = RequestBuilder.post(LOGIN_ENDPOINT, payload);

        ResponseValidator.assertThat(response)
                .statusCode(400)
                .contentTypeJson()
                .bodyNotNull("error")
                .bodyContainsText("Missing password");

        String error = response.jsonPath().getString("error");
        step("Expected error received: " + error);
    }

    @Test(groups = {"regression"},
          description = "Verify POST /login with invalid credentials returns 400")
    public void testLoginWithInvalidCredentials() {
        Map<String, String> payload = TestDataGenerator.generateLoginPayload(
                "invalid@test.com", "wrongpassword"
        );
        step("Sending POST /login with invalid credentials");

        Response response = RequestBuilder.post(LOGIN_ENDPOINT, payload);

        ResponseValidator.assertThat(response)
                .statusCode(400)
                .contentTypeJson()
                .bodyNotNull("error");

        step("Correct error returned for invalid credentials");
    }

    // =====================================================================
    //  Register Tests
    // =====================================================================

    @Test(groups = {"smoke", "regression"},
          description = "Verify POST /register with valid data returns id and token")
    public void testSuccessfulRegistration() {
        Map<String, String> payload = TestDataGenerator.generateLoginPayload(
                "eve.holt@reqres.in", "pistol"
        );
        step("Sending POST /register with: " + payload.get("email"));

        Response response = RequestBuilder.post(REGISTER_ENDPOINT, payload);

        ResponseValidator.assertThat(response)
                .statusCode(200)
                .contentTypeJson()
                .bodyNotNull("id")
                .bodyNotNull("token")
                .responseTimeLessThan(3000);

        String token = response.jsonPath().getString("token");
        int userId   = response.jsonPath().getInt("id");
        step("Registration successful. User ID: " + userId + " | Token: " + token);
    }

    @Test(groups = {"regression"},
          description = "Verify POST /register without password returns 400 error")
    public void testRegisterMissingPassword() {
        Map<String, String> payload = Map.of("email", "sydney@fife");
        step("Sending POST /register with missing password");

        Response response = RequestBuilder.post(REGISTER_ENDPOINT, payload);

        ResponseValidator.assertThat(response)
                .statusCode(400)
                .contentTypeJson()
                .bodyNotNull("error")
                .bodyContainsText("Missing password");

        step("Correct 400 error returned for missing password on register");
    }

    @Test(groups = {"regression"},
          description = "Verify POST /register with unrecognized email returns 400")
    public void testRegisterWithUnrecognizedEmail() {
        Map<String, String> payload = TestDataGenerator.generateLoginPayload(
                TestDataGenerator.randomEmail(), "somepassword"
        );
        step("Sending POST /register with random unrecognized email");

        Response response = RequestBuilder.post(REGISTER_ENDPOINT, payload);

        ResponseValidator.assertThat(response)
                .statusCode(400)
                .contentTypeJson()
                .bodyNotNull("error");

        step("Correct 400 error for unrecognized email on register");
    }
}
