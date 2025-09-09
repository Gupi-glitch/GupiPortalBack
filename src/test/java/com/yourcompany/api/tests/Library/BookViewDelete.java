//Тест для удаления книги со всеми экземплярами

package com.yourcompany.api.tests.Library;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

class BookViewDeleteTest {

    private static final String BASE_URL = "https://corp-portal-dev.strongteam.pro";
    private static final String EMAIL = "aeltsov@strongteam.tech";
    private static final String PASSWORD = "Test1234";

    // ID книги (BookView) для удаления
    private static final int BOOK_VIEW_ID = 310;

    @Test
    void testDeleteEntireBookView() {
        RestAssured.useRelaxedHTTPSValidation();

        // 1. Аутентификация
        Response authResponse = given()
                .contentType(ContentType.JSON)
                .body(String.format("{\"email\": \"%s\", \"password\": \"%s\"}", EMAIL, PASSWORD))
                .post(BASE_URL + "/auth/authentication");

        String jwtToken = authResponse.getCookie("jwtToken");
        String jsessionId = authResponse.getCookie("JSESSIONID");

        System.out.println("Удаляем всю книгу (BookView) с ID: " + BOOK_VIEW_ID);

        // 2. Проверяем существование книги перед удалением
        Response getResponse = given()
                .cookie("jwtToken", jwtToken)
                .cookie("JSESSIONID", jsessionId)
                .get(BASE_URL + "/book/" + BOOK_VIEW_ID);

        if (getResponse.getStatusCode() == 200) {
            System.out.println("Книга найдена: " + getResponse.getBody().asString());
        }

        // 3. Удаляем всю книгу через endpoint /book/view/{id}
        Response deleteResponse = given()
                .cookie("jwtToken", jwtToken)
                .cookie("JSESSIONID", jsessionId)
                .delete(BASE_URL + "/book/view/" + BOOK_VIEW_ID);

        // 4. Анализируем результат
        int statusCode = deleteResponse.getStatusCode();
        System.out.println("Статус удаления: " + statusCode);
        System.out.println("Ответ: " + deleteResponse.getBody().asString());

        if (statusCode == 204) {
            System.out.println("Книга удалена со всеми экземплярами");
        } else if (statusCode == 200) {
            System.out.println("Книга удалена");
        } else {
            System.out.println("Ошибка при удалении книги");
        }

        // 5. Проверяем, что книга действительно удалена
        Response checkResponse = given()
                .cookie("jwtToken", jwtToken)
                .cookie("JSESSIONID", jsessionId)
                .get(BASE_URL + "/book/" + BOOK_VIEW_ID);

        if (checkResponse.getStatusCode() == 404) {
            System.out.println("Подтверждение: Книга больше не существует");
        }
    }
}