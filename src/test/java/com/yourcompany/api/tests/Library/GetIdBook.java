//Тест получения книги по id

package com.yourcompany.api.tests.Library;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

class GetIdBook {

    private static final String BASE_URL = "https://corp-portal-dev.strongteam.pro";
    private static final int BOOK_VIEW_ID = 348;

    @Test
    void testGetBook() {
        RestAssured.useRelaxedHTTPSValidation();

        // 1. Аутентификация
        Response authResponse = given()
                .contentType(ContentType.JSON)
                .body("{\"email\": \"aeltsov@strongteam.tech\", \"password\": \"Test1234\"}")
                .post(BASE_URL + "/auth/authentication");

        // 2. Получаем cookies
        String jwtToken = authResponse.getCookie("jwtToken");
        String jsessionId = authResponse.getCookie("JSESSIONID");

        System.out.println("Аутентификация: " + authResponse.getStatusCode());

        // 3. Запрос конкретной книги по ID
        Response bookResponse = given()
                .cookie("jwtToken", jwtToken)
                .cookie("JSESSIONID", jsessionId)
                .get(BASE_URL + "/book/" + BOOK_VIEW_ID);

        // 4. Вывод результатов
        System.out.println("Статус запроса книги: " + bookResponse.getStatusCode());

        if (bookResponse.getStatusCode() == 200) {
            String responseBody = bookResponse.getBody().asString();
            System.out.println("Книга с ID " + BOOK_VIEW_ID + ":");
            System.out.println(responseBody);
        } else {
            System.out.println("Ошибка: " + bookResponse.getBody().asString());
        }
    }
}