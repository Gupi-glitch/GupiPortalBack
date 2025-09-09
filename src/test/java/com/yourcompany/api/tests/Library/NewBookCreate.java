//Тест для создания новой книги

package com.yourcompany.api.tests.Library;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

class NewBookCreateTest {

    private static final String BASE_URL = "https://corp-portal-dev.strongteam.pro";

    @Test
    void testCreateBook() {
        RestAssured.useRelaxedHTTPSValidation();

        // Аутентификация
        Response authResponse = given()
                .contentType(ContentType.JSON)
                .body("{\"email\": \"aeltsov@strongteam.tech\", \"password\": \"Test1234\"}")
                .post(BASE_URL + "/auth/authentication");

        String jwtToken = authResponse.getCookie("jwtToken");
        String jsessionId = authResponse.getCookie("JSESSIONID");

        // Создание книги
        String bookData = "{" +
                "\"title\": \"Test Book\"," +
                "\"author\": \"Test Author\"," +
                "\"quantity\": 1," +
                "\"description\": \"Test description\"" +
                "}";

        Response response = given()
                .contentType(ContentType.MULTIPART)
                .cookie("jwtToken", jwtToken)
                .cookie("JSESSIONID", jsessionId)
                .multiPart("createBookDTO", bookData, "application/json")
                .multiPart("file", "book.png", new byte[0], "image/png")
                .post(BASE_URL + "/book");

        System.out.println("Статус аутентификации: " + authResponse.getStatusCode());
        System.out.println("Статус создания книги: " + response.getStatusCode());
        System.out.println("Книга: " + response.getBody().asString());
    }
}