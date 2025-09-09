package com.yourcompany.api.utils;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

public class DebugAuthTest {

    @Test
    void debugAuthResponse() {
        RestAssured.useRelaxedHTTPSValidation();

        Response authResponse = given()
                .contentType(ContentType.JSON)
                .body("{\"email\": \"aeltsov@strongteam.tech\", \"password\": \"Test1234\"}")
                .post("https://corp-portal-dev.strongteam.pro/auth/authentication");

        System.out.println("=== ПОЛНЫЙ ОТВЕТ ===");
        System.out.println("Status Code: " + authResponse.getStatusCode());
        System.out.println("Response Body: " + authResponse.asString());

        System.out.println("=== ВСЕ ПОЛЯ JSON ===");
        authResponse.jsonPath().getMap("").forEach((key, value) -> {
            System.out.println(key + " = " + value);
        });

        System.out.println("=== ПОПРОБУЕМ НАЙТИ ACCESS TOKEN ===");
        String[] possibleTokenFields = {"accessToken", "token", "access_token", "jwt", "authToken"};

        for (String field : possibleTokenFields) {
            String token = authResponse.jsonPath().getString(field);
            if (token != null) {
                System.out.println("Найден токен в поле '" + field + "': " + token.substring(0, Math.min(20, token.length())) + "...");
            }
        }
    }
}