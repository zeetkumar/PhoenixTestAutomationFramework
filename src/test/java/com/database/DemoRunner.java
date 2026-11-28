package com.database;

import java.sql.SQLException;

public class DemoRunner {

	public static void main(String[] args) throws SQLException {
	DatabaseManagerOld.createConnection();
	long startTime=System.currentTimeMillis();
		
	for(int i=0;i<=200;i++) {
	DatabaseManagerOld.createConnection();
	DatabaseManagerOld.createConnection();
	DatabaseManagerOld.createConnection();
	DatabaseManagerOld.createConnection();
	}
	long endTime=System.currentTimeMillis();
	System.out.println("Duration"+(endTime-startTime)+"ms");
	}

}
