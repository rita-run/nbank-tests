package iteration1;

import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static io.restassured.RestAssured.given;

public class TransferTest {
    private static String userAuthHeader;
    private static int senderAccountId;
    private static int receiverAccountId;

    @BeforeAll
    public static void setup() {
        RestAssured.filters(
                List.of(new RequestLoggingFilter(), new ResponseLoggingFilter()));

        String username = "user" + (System.currentTimeMillis() % 10000);

        //User creation
        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic YWRtaW46YWRtaW4=")
                .body(String.format("""
                        {
                            "username": "%s",
                            "password": "User1234!",
                            "role": "USER"
                        }
                        """, username))
                .post("http://localhost:4111/api/v1/admin/users")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_CREATED);

        //Getting the created user's token
        userAuthHeader = given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(String.format("""
                        {
                           "username": "%s",
                           "password": "User1234!"
                        }
                        """, username))
                .post("http://localhost:4111/api/v1/auth/login")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .extract()
                .header("Authorization");

        //creating a new bank account and saving the id
        senderAccountId = given()
                .header("Authorization", userAuthHeader)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .post("http://localhost:4111/api/v1/accounts")
                .then()
                .statusCode(HttpStatus.SC_CREATED)
                .extract()
                .path("id");

        //creating another bank account and saving the id
        receiverAccountId = given()
                .header("Authorization", userAuthHeader)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .post("http://localhost:4111/api/v1/accounts")
                .then()
                .statusCode(HttpStatus.SC_CREATED)
                .extract()
                .path("id");

        //depositing 5000
        given()
                .header("Authorization", userAuthHeader)
                .body(String.format("""
                    {
                        "id": %s,
                        "balance": 5000
                    }
                """, senderAccountId))
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .post("http://localhost:4111/api/v1/accounts/deposit")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK);

        //depositing another 5000
        given()
                .header("Authorization", userAuthHeader)
                .body(String.format("""
                    {
                        "id": %s,
                        "balance": 5000
                    }
                """, senderAccountId))
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .post("http://localhost:4111/api/v1/accounts/deposit")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK);

        //depositing another 5000
        given()
                .header("Authorization", userAuthHeader)
                .body(String.format("""
                    {
                        "id": %s,
                        "balance": 5000
                    }
                """, senderAccountId))
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .post("http://localhost:4111/api/v1/accounts/deposit")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK);

        //depositing another 5000
        given()
                .header("Authorization", userAuthHeader)
                .body(String.format("""
                    {
                        "id": %s,
                        "balance": 5000
                    }
                """, senderAccountId))
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .post("http://localhost:4111/api/v1/accounts/deposit")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK);

        //depositing another 5000
        given()
                .header("Authorization", userAuthHeader)
                .body(String.format("""
                    {
                        "id": %s,
                        "balance": 5000
                    }
                """, senderAccountId))
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .post("http://localhost:4111/api/v1/accounts/deposit")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK);
    }

    public static Stream<Arguments> transferValidData() {
        return Stream.of(
                Arguments.of(100.00),
                Arguments.of(0.01),
                Arguments.of(0.02),
                Arguments.of(9999.99),
                Arguments.of(10000.00)
        );
    }

    public static Stream<Arguments> depositInvalidData() {
        return Stream.of(
                Arguments.of(-0.01),
                Arguments.of(0.00),
                Arguments.of(10000.01),
                Arguments.of(20000.00)
        );
    }

    @MethodSource("transferValidData")
    @ParameterizedTest
    public void userCanTransferValidAmountOfMoneyToOwnAccountTest(double amount) {
        String requestBody = String.format(
                """
                        {
                          "senderAccountId": %s,
                          "receiverAccountId": %s,
                          "amount": %s
                        }
                        """, senderAccountId, receiverAccountId, amount
        );

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", userAuthHeader)
                .body(requestBody)
                .post("http://localhost:4111/api/v1/accounts/transfer")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK);
    }

    @Test
    public void userCanTransferAmountOfMoneyThatEqualsBalanceToOwnAccountTest() {
        //creating another sending bank account and saving the id
        int anotherSenderAccountId = given()
                .header("Authorization", userAuthHeader)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .post("http://localhost:4111/api/v1/accounts")
                .then()
                .statusCode(HttpStatus.SC_CREATED)
                .extract()
                .path("id");

        //depositing 5000
        given()
                .header("Authorization", userAuthHeader)
                .body(String.format("""
                    {
                        "id": %s,
                        "balance": 5000
                    }
                """, anotherSenderAccountId))
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .post("http://localhost:4111/api/v1/accounts/deposit")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK);

        String requestBody = String.format(
                """
                        {
                          "senderAccountId": %s,
                          "receiverAccountId": %s,
                          "amount": 5000
                        }
                        """, anotherSenderAccountId, receiverAccountId
        );

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", userAuthHeader)
                .body(requestBody)
                .post("http://localhost:4111/api/v1/accounts/transfer")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK);
    }

    @Test
    public void userCanTransferMoneyToAnotherUserTest() {
        //creating another user
        String anotherUsername = "user" + (System.currentTimeMillis() % 10000);

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic YWRtaW46YWRtaW4=")
                .body(String.format("""
                        {
                            "username": "%s",
                            "password": "User1234!",
                            "role": "USER"
                        }
                        """, anotherUsername))
                .post("http://localhost:4111/api/v1/admin/users")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_CREATED);

        //Getting the created user's token
        String anotherUserAuthHeader = given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(String.format("""
                        {
                           "username": "%s",
                           "password": "User1234!"
                        }
                        """, anotherUsername))
                .post("http://localhost:4111/api/v1/auth/login")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK)
                .extract()
                .header("Authorization");

        //creating bank account for that another user's to receive transfer and saving the id
        int anotherUserReceiverAccountId = given()
                .header("Authorization", anotherUserAuthHeader)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .post("http://localhost:4111/api/v1/accounts")
                .then()
                .statusCode(HttpStatus.SC_CREATED)
                .extract()
                .path("id");

        String requestBody = String.format(
                """
                        {
                          "senderAccountId": %s,
                          "receiverAccountId": %s,
                          "amount": 5000
                        }
                        """, senderAccountId, anotherUserReceiverAccountId
        );

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", userAuthHeader)
                .body(requestBody)
                .post("http://localhost:4111/api/v1/accounts/transfer")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK);
    }

    @MethodSource("depositInvalidData")
    @ParameterizedTest
    public void userCanNotTransferInvalidAmountOfMoneyToOwnAccountTest(double amount) {
        String requestBody = String.format(
                """
                        {
                          "senderAccountId": %s,
                          "receiverAccountId": %s,
                          "amount": %s
                        }
                        """, senderAccountId, receiverAccountId, amount
        );

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", userAuthHeader)
                .body(requestBody)
                .post("http://localhost:4111/api/v1/accounts/transfer")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_BAD_REQUEST);
    }

    @Test
    public void userCanNotTransferAmountOfMoneyThatExceedsBalanceToOwnAccountTest() {
        //creating another sending bank account and saving the id
        int anotherSenderAccountId = given()
                .header("Authorization", userAuthHeader)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .post("http://localhost:4111/api/v1/accounts")
                .then()
                .statusCode(HttpStatus.SC_CREATED)
                .extract()
                .path("id");

        //depositing 5000
        given()
                .header("Authorization", userAuthHeader)
                .body(String.format("""
                    {
                        "id": %s,
                        "balance": 5000
                    }
                """, anotherSenderAccountId))
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .post("http://localhost:4111/api/v1/accounts/deposit")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK);

        String requestBody = String.format(
                """
                        {
                          "senderAccountId": %s,
                          "receiverAccountId": %s,
                          "amount": 6000
                        }
                        """, anotherSenderAccountId, receiverAccountId
        );

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", userAuthHeader)
                .body(requestBody)
                .post("http://localhost:4111/api/v1/accounts/transfer")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_BAD_REQUEST);
    }
}