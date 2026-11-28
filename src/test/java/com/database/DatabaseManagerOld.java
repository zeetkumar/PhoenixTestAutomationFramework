package com.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import com.api.utils.ConfigManager;

public class DatabaseManagerOld {

	private static final String DB_URL = ConfigManager.getProperty("DB_URL");
	private static final String DB_USER_NAME = ConfigManager.getProperty("DB_USER_NAME");
	private static final String DB_PASSWORD = ConfigManager.getProperty("DB_PASSWORD");
	private volatile static Connection conn; //Any update that happens to this conn variable!
	//all thread will be aware of it !!

	private DatabaseManagerOld() {

	}

	public static void createConnection() throws SQLException {
		if (conn==null) { // First Check which all the parallel thread will enter
			synchronized (DatabaseManagerOld.class) {
				
			
		if (conn == null) { // ONLY and only for the first Connection Request
			conn = DriverManager.getConnection(DB_URL, DB_USER_NAME, DB_PASSWORD);
			System.out.println(conn);
		}
		}
		}
	}
}
