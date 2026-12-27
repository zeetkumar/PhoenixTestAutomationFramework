
package com.api.tests;

import static com.api.utils.SpecUtil.requestspec;
import static com.api.utils.SpecUtil.responseSpec_OK;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.dataproviders.api.bean.UserBean;

public class LoginAPITest {

    private UserBean userCredentials;

    @BeforeMethod(description = "Create the Payload for the Login API")
    public void setup() {

        userCredentials = new UserBean("iamfd", "password");
    }

    @Test(
        description = "Verifying if login API is working for FD user",
        groups = { "api", "regression", "smoke" }
    )
    public void verifyLoginAPI() {

        given()
            .spec(requestspec(userCredentials))
        .when()
            .post("login")
        .then()
            .spec(responseSpec_OK())
            .body("message", equalTo("Success"))
            .and()
            .body(
                matchesJsonSchemaInClasspath(
                    "response-schema/LoginResponseSchema.json"
                )
            );
    }
}
