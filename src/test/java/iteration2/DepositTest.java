package iteration2;

import models.CreateAccountResponse;
import models.DepositMoneyResponse;
import models.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import requests.steps.AdminSteps;
import requests.steps.UserSteps;
import specs.ResponseSpecs;

import java.util.stream.Stream;

public class DepositTest extends BaseTest {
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
                Arguments.of(-0.01, "Deposit amount must be at least 0.01"),
                Arguments.of(0.00, "Deposit amount must be at least 0.01"),
                Arguments.of(5000.01, "Deposit amount cannot exceed 5000"),
                Arguments.of(6000.00, "Deposit amount cannot exceed 5000")
        );
    }

    @MethodSource("depositValidData")
    @ParameterizedTest
    public void userCanDepositValidAmountMoneyToOwnAccountTest(double amount) {
        //creating an account
        CreateAccountResponse account = UserSteps.createAccount(user);

        //getting the balance BEFORE
        double balanceBeforeDeposit = UserSteps.getBalance(user, account);

        //depositing
        DepositMoneyResponse depositMoneyResponse = UserSteps.depositMoney(
                user, account, amount, ResponseSpecs.moneyWasDeposited(), DepositMoneyResponse.class);

        //assert that the balance AFTER the deposit is the same as BEFORE balance PLUS amount
        softly.assertThat(depositMoneyResponse.getBalance()).isEqualTo(balanceBeforeDeposit + amount);
    }

    @MethodSource("depositInvalidData")
    @ParameterizedTest
    public void userCanNotDepositInvalidAmountOfMoneyToOwnAccountTest(double amount, String expectedError) {
        //creating an account
        CreateAccountResponse account = UserSteps.createAccount(user);

        //depositing
        UserSteps.depositMoney(user, account, amount, ResponseSpecs.requestReturnsBadRequest(expectedError), null);
    }

    @Test
    public void userCanNotDepositValidAmountOfMoneyToNotExistingAccountTest() {
        UserSteps.depositMoneyWithInvalidId(
                user,
                99999,
                10.00,
                ResponseSpecs.requestReturnsForbidden("Unauthorized access to account")
        );
    }

    @Test
    public void userCanNotDepositValidAmountOfMoneyToAnotherUserAccountTest() {
        User user2 = AdminSteps.createUser();
        CreateAccountResponse accountOfUser2 = UserSteps.createAccount(user2);
        UserSteps.depositMoney(
                user,
                accountOfUser2,
                100.00,
                ResponseSpecs.requestReturnsForbidden("Unauthorized access to account"),
                null
        );
    }
}