package com.api.utils;

import java.time.Duration;

import com.api.constant.Role;

public class AuthTokenDemoRunner {

	public static void main(String[] args) throws InterruptedException {
	for(int i=0;i<=100;i++) {
		String token=AuthtokenProvider.getToken(Role.FD);
		
		System.out.println(token);

	}
	}

}
