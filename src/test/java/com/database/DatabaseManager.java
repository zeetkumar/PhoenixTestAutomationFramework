package com.database;

import java.sql.Connection;
import java.sql.SQLException;

import com.api.utils.ConfigManager;
import com.api.utils.EnvUtil;
import com.api.utils.VaultDBConfig;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class DatabaseManager {

    private static boolean isVaultUp=true;
	private static final String DB_URL = loadSecret("DB_URL");
	private static final String DB_USER_NAME = loadSecret("DB_USER_NAME");
	private static final String DB_PASSWORD = loadSecret("DB_PASSWORD");
	private static final int MAXIMUM_POOL_SIZE = Integer.parseInt(ConfigManager.getProperty("MAXIMUM_POOL_SIZE"));
	private static final int MINIMUM_IDLE_COUNT = Integer.parseInt(ConfigManager.getProperty("MINIMUM_IDLE_COUNT"));
	private static final int CONNECTION_TIMEOUT_IN_SECS = Integer
			.parseInt(ConfigManager.getProperty("CONNECTION_TIMEOUT_IN_SECS"));
	private static final int IDLE_TIMEOUT_IN_SECS = Integer.parseInt(ConfigManager.getProperty("IDLE_TIMEOUT_IN_SECS"));
	private static final int MAX_LIFE_TIME_IN_MINS = Integer
			.parseInt(ConfigManager.getProperty("MAX_LIFE_TIME_IN_MINS"));
	private static final String HIKARI_CP_POOL_NAME = ConfigManager.getProperty("HIKARI_CP_POOL_NAME");

	private static HikariConfig hikariConfig;
	private volatile static HikariDataSource hikariDataSource;
	private static Connection connection = null; // Any update that happens to
	// this conn variable!
	// all thread will be aware of it !!

	private DatabaseManager() {

	}

	private static void intializePool() {
		if (hikariDataSource == null) { // First Check which all the parallel thread will enter
			synchronized (DatabaseManager.class) {

				if (hikariDataSource == null) { // ONLY and only for the first Connection Request
					HikariConfig hikariconfig = new HikariConfig();
					hikariconfig.setJdbcUrl(DB_URL);
					hikariconfig.setUsername(DB_USER_NAME);
					hikariconfig.setPassword(DB_PASSWORD);
					hikariconfig.setMaximumPoolSize(MAXIMUM_POOL_SIZE);
					hikariconfig.setMinimumIdle(MINIMUM_IDLE_COUNT);
					hikariconfig.setConnectionTimeout(CONNECTION_TIMEOUT_IN_SECS * 1000);
					hikariconfig.setIdleTimeout(IDLE_TIMEOUT_IN_SECS * 1000);
					hikariconfig.setMaxLifetime(MAX_LIFE_TIME_IN_MINS * 60 * 1000);
					hikariconfig.setPoolName(HIKARI_CP_POOL_NAME);

					hikariDataSource = new HikariDataSource(hikariconfig);
				}
			}
		}
	}

	public static Connection getConnection() throws SQLException {

		if (hikariDataSource == null) {
			intializePool(); // Automatic Intialization of HikariDatasource
		} else if (hikariDataSource.isClosed()) {
			throw new SQLException("HIKARI DATA SOURCE IS CLOSED");
		}

		connection = hikariDataSource.getConnection();

		return connection;
	}

	public static String loadSecret(String key) {
		String value = null;
		// Value will get its value from either Vault or Env
        if(isVaultUp) {
        	value = VaultDBConfig.getSecret(key);
        
		if (value == null) { // When something is wrong Vault!
			System.err.println("Vault is Down !! or some issue is with Vault");
             isVaultUp =false;
		}
		else {
			return value; // Coming from Vault
		}
         // We need to pick up data from Env !!
		System.out.println("READING VALUE FROM ENV......");
		value= EnvUtil.getValue(key);
        }	return value;
	}
	
}
