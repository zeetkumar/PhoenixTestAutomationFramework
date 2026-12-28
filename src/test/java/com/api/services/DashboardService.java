package com.api.services;

import static com.api.utils.SpecUtil.requestSpecWithAuth;
import static com.api.utils.SpecUtil.requestspec;
import static io.restassured.RestAssured.given;

import com.api.constant.Role;

import io.restassured.response.Response;

public class DashboardService {

	private static final String COUNT_ENDPOINT = "/dashboard/count";
	private static final String DETAIL_ENDPOINT="/dashboard/details";

	public Response count(Role role) {
		return given().spec(requestSpecWithAuth(role)).when().get(COUNT_ENDPOINT);
	}
	
	public Response countWithNoAuth() {
		return given().spec(requestspec()).when().get(COUNT_ENDPOINT);
	}
	public Response details(Role role, Object payload) {
		return given().spec(requestSpecWithAuth(role))
				.body(payload)
				.when().post(DETAIL_ENDPOINT);
	}

}
