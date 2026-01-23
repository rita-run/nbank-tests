package iteration2;

import generators.RandomData;
import helpers.AccountHelper;
import models.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import requests.AdminCreateUserRequester;
import requests.CreateAccountRequester;
import requests.DepositMoneyRequester;
import requests.GetAccountsRequester;
import specs.RequestSpecs;
import specs.ResponceSpecs;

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
        CreateAccountResponse accountResponse = new CreateAccountRequester(
                RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                ResponceSpecs.entityWasCreated())
                .post(null)
                .extract()
                .as(CreateAccountResponse.class);

        //Getting accounts info before the deposit
        GetAccountsResponse[] accountsArray = new GetAccountsRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                ResponceSpecs.requestReturnsOK())
                .post(null)
                .extract()
                .as(GetAccountsResponse[].class);


        //getting the balance BEFORE
        double balanceBeforeDeposit = AccountHelper.getBalanceByAccountId(accountsArray, accountResponse.getId());
//        double balanceBeforeDeposit = -1;
//
//        for (GetAccountsResponse account : accountsArray) {
//            if (account.getId() == accountResponse.getId()) {
//                balanceBeforeDeposit = account.getBalance();
//                break;
//            }
//        }

//        if (balanceBeforeDeposit == -1) {
//            throw new RuntimeException("Account with id " + accountResponse.getId() + " not found");
//        }

        //depositing money to the account
        //preparing request
        DepositMoneyRequest depositMoneyRequest = DepositMoneyRequest.builder()
                .id(accountResponse.getId())
                .balance(amount)
                .build();

        //depositing
        DepositMoneyResponse depositMoneyResponse = new DepositMoneyRequester(
                RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                ResponceSpecs.moneyWasDeposit())
                .post(depositMoneyRequest).extract().as(DepositMoneyResponse.class);


        //assert that the balance AFTER the deposit is the same as BEFORE balance PLUS amount
        softly.assertThat(depositMoneyResponse.getBalance()).isEqualTo(balanceBeforeDeposit + amount);
    }

    @MethodSource("depositInvalidData")
    @ParameterizedTest
    public void userCanNotDepositInvalidAmountOfMoneyToOwnAccountTest(double balance, String expectedError) {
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
        CreateAccountResponse accountResponse = new CreateAccountRequester(
                RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                ResponceSpecs.entityWasCreated())
                .post(null)
                .extract()
                .as(CreateAccountResponse.class);

        //Depositing money to the account
        //Preparing request
        DepositMoneyRequest depositMoneyRequest = DepositMoneyRequest.builder()
                .id(accountResponse.getId())
                .balance(balance)
                .build();

        //depositing and checking expected error
        new DepositMoneyRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                ResponceSpecs.requestReturnsBadRequest(expectedError))
                .post(depositMoneyRequest);
    }

    @Test
    public void userCanNotDepositValidAmountOfMoneyToNotExistingAccountTest() {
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
        CreateAccountResponse accountResponse = new CreateAccountRequester(
                RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                ResponceSpecs.entityWasCreated())
                .post(null)
                .extract()
                .as(CreateAccountResponse.class);

        //Depositing money to the account
        //Preparing request
        DepositMoneyRequest depositMoneyRequest = DepositMoneyRequest.builder()
                .id(AccountHelper.getNonExistingAccountId())
                .balance(RandomData.getValidDepositAmount())
                .build();

        //depositing and checking expected error
        new DepositMoneyRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                ResponceSpecs.requestReturnsForbidden("Unauthorized access to account"))
                .post(depositMoneyRequest);
    }

    @Test
    public void userCanNotDepositValidAmountOfMoneyToAnotherUserAccountTest() {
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

        //Depositing money to the account
        //Preparing request
        DepositMoneyRequest depositMoneyRequest = DepositMoneyRequest.builder()
                .id(user2Account.getId())
                .balance(10.00)
                .build();

        //depositing and checking expected error
        new DepositMoneyRequester(RequestSpecs.authAsUser(user1.getUsername(), user1.getPassword()),
                ResponceSpecs.requestReturnsForbidden("Unauthorized access to account"))
                .post(depositMoneyRequest);
    }
}