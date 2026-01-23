package iteration2;

import generators.RandomData;
import helpers.AccountHelper;
import models.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import requests.*;
import specs.RequestSpecs;
import specs.ResponceSpecs;

import java.util.stream.Stream;

import static io.restassured.RestAssured.given;

public class TransferTest extends BaseTest {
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
        //preparing data for creating a user
        CreateUserRequest userRequest = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        //creating user
        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponceSpecs.entityWasCreated())
                .post(userRequest);

        //creating an account
        CreateAccountResponse account1 = new CreateAccountRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                ResponceSpecs.entityWasCreated())
                .post(null)
                .extract()
                .as(CreateAccountResponse.class);

        //creating another account
        CreateAccountResponse account2 = new CreateAccountRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                ResponceSpecs.entityWasCreated())
                .post(null)
                .extract()
                .as(CreateAccountResponse.class);

        //Depositing money to the 1st account
        //Preparing request
        DepositMoneyRequest depositMoneyRequest = DepositMoneyRequest.builder()
                .id(account1.getId())
                .balance(RandomData.getValidDepositAmount())
                .build();

        //depositing
        DepositMoneyRequester requester = new DepositMoneyRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                ResponceSpecs.moneyWasDeposit());

        for (int i = 0; i < 5; i++) {
            requester.post(depositMoneyRequest);
        }

        //Getting accounts info before the deposit
        GetAccountsResponse[] accountsBefore = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                ResponceSpecs.requestReturnsOK())
                .post(null)
                .extract()
                .as(GetAccountsResponse[].class);

        //getting the balance BEFORE
        double balanceBeforeTransfer = AccountHelper.getBalanceByAccountId(accountsBefore, account2.getId());

        //transferring money from the 1st acc to the second
        //Preparing request
        TransferRequest transferRequest = TransferRequest.builder()
                .senderAccountId(account1.getId())
                .receiverAccountId(account2.getId())
                .amount(amount)
                .build();

        //sending transfer request
        TransferResponse transferResponse = new TransferRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                ResponceSpecs.moneyWasTransferred())
                .post(transferRequest)
                        .extract()
                                .as(TransferResponse.class);

        //Getting accounts info AFTER the deposit
        GetAccountsResponse[] accountsAfter = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                ResponceSpecs.requestReturnsOK())
                .post(null)
                .extract()
                .as(GetAccountsResponse[].class);

        //getting the balance AFTER
        double balanceAfterTransfer = AccountHelper.getBalanceByAccountId(accountsAfter, account2.getId());

        //assert that the balance AFTER the transfer is the same as BEFORE balance PLUS amount
        softly.assertThat(balanceAfterTransfer).isEqualTo(balanceBeforeTransfer + amount);
    }

    @Test
    public void userCanTransferAmountOfMoneyThatEqualsBalanceToOwnAccountTest() {
        double amount = RandomData.getValidDepositAmount();

        //preparing data for creating a user
        CreateUserRequest userRequest = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        //creating user
        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponceSpecs.entityWasCreated())
                .post(userRequest);

        //creating an account
        CreateAccountResponse account1 = new CreateAccountRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                ResponceSpecs.entityWasCreated())
                .post(null)
                .extract()
                .as(CreateAccountResponse.class);

        //creating another account
        CreateAccountResponse account2 = new CreateAccountRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                ResponceSpecs.entityWasCreated())
                .post(null)
                .extract()
                .as(CreateAccountResponse.class);

        //Preparing request for depositing money to the 1st account
        DepositMoneyRequest depositMoneyRequest = DepositMoneyRequest.builder()
                .id(account1.getId())
                .balance(amount)
                .build();

        //Depositing money to the 1st account
        new DepositMoneyRequester(
                RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                ResponceSpecs.moneyWasDeposit())
                .post(depositMoneyRequest);

        //Getting accounts info before the deposit
        GetAccountsResponse[] accountsBefore = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                ResponceSpecs.requestReturnsOK())
                .post(null)
                .extract()
                .as(GetAccountsResponse[].class);


        //getting the balance BEFORE
        double balanceBeforeTransfer = AccountHelper.getBalanceByAccountId(accountsBefore, account2.getId());

        //transferring money from the 1st acc to the second
        //Preparing request
        TransferRequest transferRequest = TransferRequest.builder()
                .senderAccountId(account1.getId())
                .receiverAccountId(account2.getId())
                .amount(amount)
                .build();

        //sending transfer request
        new TransferRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                ResponceSpecs.moneyWasTransferred())
                .post(transferRequest);

        //Getting accounts info AFTER the deposit
        GetAccountsResponse[] accountsAfter = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                ResponceSpecs.requestReturnsOK())
                .post(null)
                .extract()
                .as(GetAccountsResponse[].class);

        //getting the balance AFTER
        double balanceAfterTransfer = AccountHelper.getBalanceByAccountId(accountsAfter, account2.getId());

        //assert that the balance AFTER the transfer is the same as BEFORE balance PLUS amount
        softly.assertThat(balanceAfterTransfer).isEqualTo(balanceBeforeTransfer + amount);
    }

    @Test
    public void userCanTransferMoneyToAnotherUserTest() {
        double amount = RandomData.getValidDepositAmount();

        //preparing data for creating user 1
        CreateUserRequest user1 = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        //creating user 1
        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponceSpecs.entityWasCreated())
                .post(user1);

        //creating an account for user 1
        CreateAccountResponse user1Account = new CreateAccountRequester(
                RequestSpecs.authAsUser(user1.getUsername(), user1.getPassword()),
                ResponceSpecs.entityWasCreated())
                .post(null)
                .extract()
                .as(CreateAccountResponse.class);

        //preparing data for creating the second user
        CreateUserRequest user2 = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        //creating the second user
        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponceSpecs.entityWasCreated())
                .post(user2);

        //creating the second user's account
        CreateAccountResponse user2Account = new CreateAccountRequester(
                RequestSpecs.authAsUser(user2.getUsername(), user2.getPassword()),
                ResponceSpecs.entityWasCreated())
                .post(null)
                .extract()
                .as(CreateAccountResponse.class);

        //Preparing request for depositing money to the 1st account
        DepositMoneyRequest depositMoneyRequest = DepositMoneyRequest.builder()
                .id(user1Account.getId())
                .balance(amount)
                .build();

        //Depositing money to the 1st account
        new DepositMoneyRequester(
                RequestSpecs.authAsUser(user1.getUsername(), user1.getPassword()),
                ResponceSpecs.moneyWasDeposit())
                .post(depositMoneyRequest);

        //Getting accounts info before the deposit
        GetAccountsResponse[] accountsBefore = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        user2.getUsername(),
                        user2.getPassword()),
                ResponceSpecs.requestReturnsOK())
                .post(null)
                .extract()
                .as(GetAccountsResponse[].class);

        //getting the balance BEFORE
        double balanceBeforeTransfer = AccountHelper.getBalanceByAccountId(accountsBefore, user2Account.getId());

        //Preparing request for transferring money
        TransferRequest transferRequest = TransferRequest.builder()
                .senderAccountId(user1Account.getId())
                .receiverAccountId(user2Account.getId())
                .amount(amount)
                .build();

        //Transferring money to the 2nd user's account
        new TransferRequester(
                RequestSpecs.authAsUser(user1.getUsername(), user1.getPassword()),
                ResponceSpecs.moneyWasTransferred())
                .post(transferRequest);

        //Getting accounts info AFTER the deposit
        GetAccountsResponse[] accountsAfter = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        user2.getUsername(),
                        user2.getPassword()),
                ResponceSpecs.requestReturnsOK())
                .post(null)
                .extract()
                .as(GetAccountsResponse[].class);

        //getting the balance AFTER
        double balanceAfterTransfer = AccountHelper.getBalanceByAccountId(accountsAfter, user2Account.getId());

        //assert that the balance AFTER the transfer is the same as BEFORE balance PLUS amount
        softly.assertThat(balanceAfterTransfer).isEqualTo(balanceBeforeTransfer + amount);
    }

    @MethodSource("transferInvalidData")
    @ParameterizedTest
    public void userCanNotTransferInvalidAmountOfMoneyToOwnAccountTest(double amount, String expectedError) {
        //preparing data for creating user 1
        CreateUserRequest user = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        //creating user 1
        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponceSpecs.entityWasCreated())
                .post(user);

        //creating an account for user 1
        CreateAccountResponse account1 = new CreateAccountRequester(
                RequestSpecs.authAsUser(user.getUsername(), user.getPassword()),
                ResponceSpecs.entityWasCreated())
                .post(null)
                .extract()
                .as(CreateAccountResponse.class);

        //creating another account
        CreateAccountResponse account2 = new CreateAccountRequester(RequestSpecs.authAsUser(user.getUsername(), user.getPassword()),
                ResponceSpecs.entityWasCreated())
                .post(null)
                .extract()
                .as(CreateAccountResponse.class);

        //Preparing request for depositing money to the 1st account
        DepositMoneyRequest depositMoneyRequest = DepositMoneyRequest.builder()
                .id(account1.getId())
                .balance(5000.00)
                .build();

        //Depositing money to the 1st account
        new DepositMoneyRequester(
                RequestSpecs.authAsUser(user.getUsername(), user.getPassword()),
                ResponceSpecs.moneyWasDeposit())
                .post(depositMoneyRequest);

        //transferring money from the 1st acc to the second
        //Preparing request
        TransferRequest transferRequest = TransferRequest.builder()
                .senderAccountId(account1.getId())
                .receiverAccountId(account2.getId())
                .amount(amount)
                .build();

        //sending transfer request
        new TransferRequester(RequestSpecs.authAsUser(user.getUsername(), user.getPassword()),
                ResponceSpecs.requestReturnsBadRequest(expectedError))
                .post(transferRequest);
    }

    @Test
    public void userCanNotTransferAmountOfMoneyThatExceedsBalanceToOwnAccountTest() {
        double depositAmount = RandomData.getValidDepositAmount();
        double transferAmount = depositAmount + 0.01;

        //preparing data for creating user 1
        CreateUserRequest user = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        //creating user 1
        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponceSpecs.entityWasCreated())
                .post(user);

        //creating an account for user 1
        CreateAccountResponse account1 = new CreateAccountRequester(
                RequestSpecs.authAsUser(user.getUsername(), user.getPassword()),
                ResponceSpecs.entityWasCreated())
                .post(null)
                .extract()
                .as(CreateAccountResponse.class);

        //creating another account
        CreateAccountResponse account2 = new CreateAccountRequester(RequestSpecs.authAsUser(user.getUsername(), user.getPassword()),
                ResponceSpecs.entityWasCreated())
                .post(null)
                .extract()
                .as(CreateAccountResponse.class);

        //Preparing request for depositing money to the 1st account
        DepositMoneyRequest depositMoneyRequest = DepositMoneyRequest.builder()
                .id(account1.getId())
                .balance(depositAmount)
                .build();

        //Depositing money to the 1st account
        new DepositMoneyRequester(
                RequestSpecs.authAsUser(user.getUsername(), user.getPassword()),
                ResponceSpecs.moneyWasDeposit())
                .post(depositMoneyRequest);

        //transferring money from the 1st acc to the second
        //Preparing request
        TransferRequest transferRequest = TransferRequest.builder()
                .senderAccountId(account1.getId())
                .receiverAccountId(account2.getId())
                .amount(transferAmount)
                .build();

        //sending transfer request
        new TransferRequester(RequestSpecs.authAsUser(user.getUsername(), user.getPassword()),
                ResponceSpecs.requestReturnsBadRequest("Invalid transfer: insufficient funds or invalid accounts"))
                .post(transferRequest);
    }
}