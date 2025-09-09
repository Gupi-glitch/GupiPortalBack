//Тест для получения забронированных книг

package com.yourcompany.api.tests.Library;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

class GetMyBook {

    private static final String BASE_URL = "https://corp-portal-dev.strongteam.pro";

    @Test
    void testGetMyBook() {
        RestAssured.useRelaxedHTTPSValidation();

        // 1. Аутентификация
        Response authResponse = given()
                .contentType(ContentType.JSON)
                .body("{\"email\": \"aeltsov@strongteam.tech\", \"password\": \"Test1234\"}")
                .post(BASE_URL + "/auth/authentication");

        // 2. Получаем cookies
        String jwtToken = authResponse.getCookie("jwtToken");
        String jsessionId = authResponse.getCookie("JSESSIONID");

        System.out.println("Статус аутентификации: " + authResponse.getStatusCode());

        // 3. Запрос моих книг с cookies
        Response booksResponse = given()
                .cookie("jwtToken", jwtToken)
                .cookie("JSESSIONID", jsessionId)
                .get(BASE_URL + "/book/my");

        // 4. Вывод результатов
        System.out.println("Статус запроса моих книг: " + booksResponse.getStatusCode());

        if (booksResponse.getStatusCode() == 200) {
            String responseBody = booksResponse.getBody().asString();

            // Проверяем структуру ответа
            if (responseBody.contains("\"dtos\":[]") && responseBody.contains("\"count\":0")) {
                System.out.println("Книги отсутствуют");
            } else {
                System.out.println("Список моих книг:");
                System.out.println(responseBody);

                // Можно также распарсить JSON для более красивого вывода
                int count = booksResponse.jsonPath().getInt("count");
                System.out.println("Количество книг: " + count);
            }
        } else {
            System.out.println("Ошибка при запросе: " + booksResponse.getBody().asString());
        }
    }
}