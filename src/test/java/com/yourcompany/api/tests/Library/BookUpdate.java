//Тест для обновления данных книги

package com.yourcompany.api.tests.Library;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

class BookUpdateTest {

    private static final String BASE_URL = "https://corp-portal-dev.strongteam.pro";

    @Test
    void testUpdateBook() {
        RestAssured.useRelaxedHTTPSValidation();

        // 1. Аутентификация
        Response authResponse = given()
                .contentType(ContentType.JSON)
                .body("{\"email\": \"aeltsov@strongteam.tech\", \"password\": \"Test1234\"}")
                .post(BASE_URL + "/auth/authentication");

        String jwtToken = authResponse.getCookie("jwtToken");
        String jsessionId = authResponse.getCookie("JSESSIONID");

        // 2. Создаем книгу для получения ID
        String bookData = "{" +
                "\"title\": \"Original Book\"," +
                "\"author\": \"Original Author\"," +
                "\"quantity\": 1," +
                "\"description\": \"Original description\"" +
                "}";

        Response createResponse = given()
                .contentType(ContentType.MULTIPART)
                .cookie("jwtToken", jwtToken)
                .cookie("JSESSIONID", jsessionId)
                .multiPart("createBookDTO", bookData, "application/json")
                .multiPart("file", "book.png", new byte[0], "image/png")
                .post(BASE_URL + "/book");

        // Извлекаем ID созданной книги из ответа
        int bookId = createResponse.jsonPath().getInt("id");
        System.out.println("Created book ID: " + bookId);

        // 3. Подготавливаем данные для обновления
        String updateData = "{" +
                "\"bookViewId\": " + bookId + "," +
                "\"title\": \"Updated Book Title\"," +
                "\"author\": \"Updated Author\"," +
                "\"description\": \"Updated description\"" +
                "}";

        // 4. Обновляем книгу
        Response updateResponse = given()
                .contentType(ContentType.MULTIPART)
                .cookie("jwtToken", jwtToken)
                .cookie("JSESSIONID", jsessionId)
                .multiPart("data", updateData, "application/json")
                .multiPart("file", "updated.png", new byte[0], "image/png")
                .patch(BASE_URL + "/book/update");

        System.out.println("Update status: " + updateResponse.getStatusCode());
        System.out.println("Update response: " + updateResponse.getBody().asString());

        // 5. Проверяем, что обновление прошло успешно
        updateResponse.then().statusCode(200);
    }
}