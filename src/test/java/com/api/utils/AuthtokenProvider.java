package com.api.utils;


import static com.api.constant.Role.ENG;
import static com.api.constant.Role.FD;
import static com.api.constant.Role.QC;
import static com.api.constant.Role.SUP;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.api.constant.Role;
import com.api.request.model.UserCredentilas;

import io.restassured.http.ContentType;

public class AuthtokenProvider {
	private static Map<Role,String> tokenCache =new ConcurrentHashMap<Role,String>();
	private AuthtokenProvider() {
		 
	}

	public static String getToken(Role role) {
		// I want to make the request for the login api and we want to extract the token
		// print it on console!!
	
		if(tokenCache.containsKey(role)) {
			return tokenCache.get(role);
		}
		
		
		
		
		UserCredentilas userCredentilas=null;
		if(role==FD) {
			userCredentilas= new UserCredentilas("iamfd","password");
		}
		else if(role==SUP) {
			userCredentilas= new UserCredentilas("iamsup","password");
		}
		else if(role==ENG) {
			userCredentilas= new UserCredentilas("iameng","password");
		}
		else if(role==QC) {
			userCredentilas= new UserCredentilas("iamqc","password");
		}
	String token = given()
		.baseUri(ConfigManager.getProperty("BASE_URI"))
		.contentType(ContentType.JSON)
		.body(userCredentilas)
		.when()
		.post("login")
		.then()
		.log().ifValidationFails()
		.statusCode(200)
		.body("message",equalTo("Success"))
		.extract()
		.body()
		.jsonPath()
		.getString("data.token");
	System.out.println("--------------------");
	System.out.println(token);
	
	tokenCache.put(role, token);
	return token;

	}

}

