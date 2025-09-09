package com.yourcompany.api.utils;

import java.io.InputStream;
import java.util.Properties;

public class Config {
    private static final Properties properties = new Properties();

    static {
        try (InputStream input = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (Exception e) {
            System.out.println("Using default config");
        }
    }

    public static String getBaseUrl() {
        return properties.getProperty("base.url");
    }

    public static String getAuthLoginEndpoint() {
        return properties.getProperty("auth.login.endpoint");
    }

    public static String getAuthUsername() {
        return properties.getProperty("auth.username");
    }

    public static String getAuthPassword() {
        return properties.getProperty("auth.password");
    }
}