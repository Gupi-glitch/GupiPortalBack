//Тест для получения списка всех книг

package com.yourcompany.api.tests.Library;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

class AllBooks {

    private static final String BASE_URL = "https://corp-portal-dev.strongteam.pro";

    @Test
    void testGetBooks() {
        RestAssured.useRelaxedHTTPSValidation();

        // 1. Аутентификация
        Response authResponse = given()
                .contentType(ContentType.JSON)
                .body("{\"email\": \"aeltsov@strongteam.tech\", \"password\": \"Test1234\"}")
                .post(BASE_URL + "/auth/authentication");

        // 2. Получаем cookies
        String jwtToken = authResponse.getCookie("jwtToken");
        String jsessionId = authResponse.getCookie("JSESSIONID");

        // 3. Запрос книг с cookies
        Response booksResponse = given()
                .cookie("jwtToken", jwtToken)
                .cookie("JSESSIONID", jsessionId)
                .get(BASE_URL + "/book");

        // 4. Вывод результатов
        System.out.println("Статус аутентификации: " + authResponse.getStatusCode());
        System.out.println("Статус запроса книг: " + booksResponse.getStatusCode());

        // Выводим книги списком
        if (booksResponse.getStatusCode() == 200) {
            String responseBody = booksResponse.getBody().asString();
            System.out.println("Список книг:");
            System.out.println(responseBody); // JSON массив книг

            // Если хотим красиво отформатировать, можно использовать:
            // System.out.println(booksResponse.getBody().asPrettyString());
        } else {
            System.out.println("Ответ: " + booksResponse.getBody().asString());
        }
    }
}