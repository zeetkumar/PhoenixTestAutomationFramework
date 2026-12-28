package com.api.tests;

import static com.api.constant.Role.FD;
import static com.api.utils.SpecUtil.responseSpec_OK;
import static com.api.utils.SpecUtil.responseSpec_TEXT;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.api.services.DashboardService;

public class CountAPITest {
private	DashboardService dashboardService;

	@BeforeMethod(description = "Setting up the DashboardService instance")
	public void setup() {
		dashboardService = new DashboardService();
	}
	
	@Test  (description="Verify if the Count API response is shown correctly", groups={"api","smoke","regression"})
public void verifyCountAPIResponse() {

		dashboardService.count(FD)
	.then()
	.spec(responseSpec_OK())
	.body("message",equalTo("Success"))
	.body("data",notNullValue())
	.body("data.size()",equalTo(3))
	.body("data.count",everyItem(greaterThanOrEqualTo(0)))
	.body("data.label",everyItem(not(blankOrNullString())))
	.body(matchesJsonSchemaInClasspath("response-schema/CountAPIResponsesSchema-FD.json"))
	.body("data.key",containsInAnyOrder("pending_fst_assignment","pending_for_delivery","created_today"));
}
	
	@Test (description="Verify if the Count API is giving correct status code for Invalid token", groups={"api","negative","smoke","regression"})
	public void countAPITest_MissingAuthToken() {
		dashboardService.countWithNoAuth()
		.then()
		.spec(responseSpec_TEXT(401));
	}
}
