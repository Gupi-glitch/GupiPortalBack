//Тест для отмены бронирования книги

package com.yourcompany.api.tests.Library;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

class CancelReserveBookTest {

    private static final String BASE_URL = "https://corp-portal-dev.strongteam.pro";
    private static final String EMAIL = "aeltsov@strongteam.tech";
    private static final String PASSWORD = "Test1234";

    // ID экземпляра книги для отмены бронирования
    private static final int BOOK_INSTANCE_ID = 44405;

    @Test
    void testCancelBookReservation() {
        RestAssured.useRelaxedHTTPSValidation();

        // 1. Аутентификация
        Response authResponse = given()
                .contentType(ContentType.JSON)
                .body(String.format("{\"email\": \"%s\", \"password\": \"%s\"}", EMAIL, PASSWORD))
                .post(BASE_URL + "/auth/authentication");

        String jwtToken = authResponse.getCookie("jwtToken");
        String jsessionId = authResponse.getCookie("JSESSIONID");

        System.out.println("Отмена бронирования экземпляра книги с ID: " + BOOK_INSTANCE_ID);

        // 2. Отменяем бронирование экземпляра книги
        Response cancelResponse = given()
                .cookie("jwtToken", jwtToken)
                .cookie("JSESSIONID", jsessionId)
                .patch(BASE_URL + "/book/unreserve/" + BOOK_INSTANCE_ID);

        // 3. Анализируем результат
        int statusCode = cancelResponse.getStatusCode();
        String responseBody = cancelResponse.getBody().asString();

        System.out.println("Статус: " + statusCode);
        System.out.println("Ответ: " + responseBody);

        if (statusCode == 200) {
            System.out.println("Успех: Бронирование отменено");
            System.out.println("Статус изменен на: Доступна");
        } else {
            System.out.println("Ошибка при отмене бронирования");
        }
    }
}