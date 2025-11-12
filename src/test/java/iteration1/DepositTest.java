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

public class DepositTest {
    private static String userAuthHeader;
    private static int accountId;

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
        accountId = given()
                .header("Authorization", userAuthHeader)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .post("http://localhost:4111/api/v1/accounts")
                .then()
                .statusCode(HttpStatus.SC_CREATED)
                .extract()
                .path("id");
    }

    public static Stream<Arguments> depositValidData() {
        return Stream.of(
                Arguments.of(100.00),
                Arguments.of(0.01),
                Arguments.of(0.02),
                Arguments.of(4999.99),
                Arguments.of(5000.00)
        );
    }

    public static Stream<Arguments> depositInvalidData() {
        return Stream.of(
                Arguments.of(-0.01),
                Arguments.of(0.00),
                Arguments.of(5000.01),
                Arguments.of(6000.00)
        );
    }

    @MethodSource("depositValidData")
    @ParameterizedTest
    public void userCanDepositValidAmountMoneyToOwnAccountTest(double balance) {
        String requestBody = String.format(
                """
                        {
                         "id": %s,
                         "balance": %s
                        }
                        """, accountId, balance
        );

        given()
                .header("Authorization", userAuthHeader)
                .body(requestBody)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .post("http://localhost:4111/api/v1/accounts/deposit")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_OK);
    }

    @MethodSource("depositInvalidData")
    @ParameterizedTest
    public void userCanNotDepositInvalidAmountOfMoneyToOwnAccountTest(double balance) {
        String requestBody = String.format(
                """
                        {
                        "id": %s,
                        "balance": %s
                        }
                        """, accountId, balance
        );

        given()
                .header("Authorization", userAuthHeader)
                .body(requestBody)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .post("http://localhost:4111/api/v1/accounts/deposit")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_BAD_REQUEST);
    }

    @Test
    public void userCanNotDepositValidAmountOfMoneyToNotExistingAccountTest() {
        given()
                .header("Authorization", userAuthHeader)
                .body("""
                    {
                        "id": 30,
                        "balance": 5000
                    }
                """)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .post("http://localhost:4111/api/v1/accounts/deposit")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_FORBIDDEN);
    }

    @Test
    public void userCanNotDepositValidAmountOfMoneyToAnotherUserAccountTest() {
        String anotherUsername = "anotherUser" + (System.currentTimeMillis() % 10000);

        //Creating another user account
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

        //Creating a new bank account for this second user and saving the id
        int anotherUserAccountId = given()
                .header("Authorization", anotherUserAuthHeader)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .post("http://localhost:4111/api/v1/accounts")
                .then()
                .statusCode(HttpStatus.SC_CREATED)
                .extract()
                .path("id");

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", userAuthHeader)
                .body(String.format("""
                    {
                        "id": %s,
                        "balance": 5000
                    }
                """, anotherUserAccountId))
                .post("http://localhost:4111/api/v1/accounts/deposit")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_FORBIDDEN);
    }
}