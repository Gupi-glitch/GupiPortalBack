//Тест для удаления экземпляра книги

package com.yourcompany.api.tests.Library;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

class BookInstanceDeleteTest {

    private static final String BASE_URL = "https://corp-portal-dev.strongteam.pro";
    private static final String EMAIL = "aeltsov@strongteam.tech";
    private static final String PASSWORD = "Test1234";

    // ID экземпляра книги для удаления
    private static final int BOOK_INSTANCE_ID = 44233;

    @Test
    void testDeleteBookInstance() {
        RestAssured.useRelaxedHTTPSValidation();

        // 1. Аутентификация
        Response authResponse = given()
                .contentType(ContentType.JSON)
                .body(String.format("{\"email\": \"%s\", \"password\": \"%s\"}", EMAIL, PASSWORD))
                .post(BASE_URL + "/auth/authentication");

        String jwtToken = authResponse.getCookie("jwtToken");
        String jsessionId = authResponse.getCookie("JSESSIONID");

        System.out.println("Удаляем экземпляр книги с ID: " + BOOK_INSTANCE_ID);

        // 2. Пробуем удалить экземпляр
        Response deleteResponse = given()
                .cookie("jwtToken", jwtToken)
                .cookie("JSESSIONID", jsessionId)
                .delete(BASE_URL + "/book/" + BOOK_INSTANCE_ID);

        // 3. Анализируем результат
        int statusCode = deleteResponse.getStatusCode();
        String responseBody = deleteResponse.getBody().asString();

        System.out.println("Статус: " + statusCode);
        System.out.println("Ответ: " + responseBody);

        // 4. Проверяем, существует ли книга после удаления
        if (statusCode == 404) {
            checkIfBookExists(jwtToken, jsessionId);
        }
    }

    private void checkIfBookExists(String jwtToken, String jsessionId) {
        // Проверяем любую книгу чтобы понять, есть ли доступ к книгам вообще
        Response booksResponse = given()
                .cookie("jwtToken", jwtToken)
                .cookie("JSESSIONID", jsessionId)
                .get(BASE_URL + "/book/all");

        if (booksResponse.getStatusCode() == 200) {
            System.out.println("Экземпляр не найден, но другие книги существуют");
        } else {
            System.out.println("Нет доступа к книгам или книги не существуют");
        }
    }
}