
package com.api.services;

import static com.api.utils.SpecUtil.requestspec;
import static io.restassured.RestAssured.given;

import io.restassured.response.Response;

public class AuthService {

    // Login API endpoint
    private static final String LOGIN_ENDPOINT = "/login";

    public Response login(Object userCredentials) {

        Response response = given()
                .spec(requestspec(userCredentials))
                .header("Dummy","123")
            .when()
                .post(LOGIN_ENDPOINT);

        return response;
    }
}
