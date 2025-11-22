package iteration2;

import models.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import requests.steps.AdminSteps;
import requests.steps.UserSteps;
import specs.ResponseSpecs;

import java.util.stream.Stream;

public class TransferTest extends BaseTest {
    private CreateAccountResponse account1;
    @BeforeEach
    public void setUp() {
        //creating an account
        account1 = UserSteps.createAccount(user);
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

    public static Stream<Arguments> transferInvalidData() {
        return Stream.of(
                Arguments.of(-0.01, "Transfer amount must be at least 0.01"),
                Arguments.of(0.00, "Transfer amount must be at least 0.01"),
                Arguments.of(10000.01, "Transfer amount cannot exceed 10000"),
                Arguments.of(20000.00, "Transfer amount cannot exceed 10000")
        );
    }

    @MethodSource("transferValidData")
    @ParameterizedTest
    public void userCanTransferValidAmountOfMoneyToOwnAccountTest(double amount) {
        //creating another account
        CreateAccountResponse account2 = UserSteps.createAccount(user);

        //depositing
        for (int i = 1; i < 11; i++) {
            UserSteps.depositMoney(
                    user, account1, 5000.00, ResponseSpecs.moneyWasDeposited(), DepositMoneyResponse.class);
        }

        //getting the balance BEFORE transfer
        double balanceBeforeTransfer = UserSteps.getBalance(user, account2);

        //transferring money from the 1st acc to the second
        UserSteps.transferMoney(
                user,
                account1,
                account2,
                amount,
                ResponseSpecs.moneyWasTransferred(),
                TransferResponse.class);

        //Getting accounts info AFTER the transfer
        double balanceAfterTransfer = UserSteps.getBalance(user, account2);

        softly.assertThat(balanceAfterTransfer).isEqualTo(balanceBeforeTransfer + amount);
    }

    @Test
    public void userCanTransferAmountOfMoneyThatEqualsBalanceToOwnAccountTest() {
        double amount = 5000.00;
        //creating another account
        CreateAccountResponse account2 = UserSteps.createAccount(user);

        //depositing
        UserSteps.depositMoney(
                user, account1, amount, ResponseSpecs.moneyWasDeposited(), DepositMoneyResponse.class);

        //getting the balance BEFORE transfer
        double balanceBeforeTransfer = UserSteps.getBalance(user, account2);

        //transferring money from the 1st acc to the second
        UserSteps.transferMoney(
                user,
                account1,
                account2,
                amount,
                ResponseSpecs.moneyWasTransferred(),
                TransferResponse.class);

        //Getting accounts info AFTER the transfer
        double balanceAfterTransfer = UserSteps.getBalance(user, account2);

        softly.assertThat(balanceAfterTransfer).isEqualTo(balanceBeforeTransfer + amount);
    }

    @Test
    public void userCanTransferMoneyToAnotherUserTest() {
        double amount = 5000.00;
        //creating another user
        User user2 = AdminSteps.createUser();

        //creating an account for the user1
        CreateAccountResponse user2account = UserSteps.createAccount(user2);

        //depositing money
        UserSteps.depositMoney(user, account1, amount, ResponseSpecs.moneyWasDeposited(), DepositMoneyResponse.class);

        //balance BEFORE
        double balanceBeforeTransfer = UserSteps.getBalance(user2, user2account);

        //transferring money from user1 to user2
        UserSteps.transferMoney(user, account1, user2account, amount,
                ResponseSpecs.moneyWasTransferred(),
                TransferResponse.class);

        //balance AFTER
        double balanceAfterTransfer = UserSteps.getBalance(user2, user2account);

        //assert that the balance AFTER the transferMoney is the same as BEFORE balance PLUS amount
        softly.assertThat(balanceAfterTransfer).isEqualTo(balanceBeforeTransfer + amount);
    }

    @MethodSource("transferInvalidData")
    @ParameterizedTest
    public void userCanNotTransferInvalidAmountOfMoneyToOwnAccountTest(double amount, String expectedError) {
        //creating another account
        CreateAccountResponse account2 = UserSteps.createAccount(user);

        //depositing
        UserSteps.depositMoney(
                user, account1, 5000.00, ResponseSpecs.moneyWasDeposited(), DepositMoneyResponse.class);

        //trying to transfer the money
        UserSteps.transferMoney(user, account1, account2, amount,
                ResponseSpecs.requestReturnsBadRequest(expectedError), null);
    }

    @Test
    public void userCanNotTransferAmountOfMoneyThatExceedsBalanceToOwnAccountTest() {
        //creating another account
        CreateAccountResponse account2 = UserSteps.createAccount(user);

        //depositing
        UserSteps.depositMoney(
                user, account1, 5000.00, ResponseSpecs.moneyWasDeposited(), DepositMoneyResponse.class);

        //trying to transfer the money
        UserSteps.transferMoney(user, account1, account2, 6000.00,
                ResponseSpecs.requestReturnsBadRequest(
                        "Invalid transfer: insufficient funds or invalid accounts"),
                null);
    }
}