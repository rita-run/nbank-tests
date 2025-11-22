package requests.steps;

import io.restassured.specification.ResponseSpecification;
import models.*;
import requests.skeleton.Endpoint;
import requests.skeleton.requesters.CrudRequester;
import requests.skeleton.requesters.ValidatedCrudRequester;
import specs.RequestSpecs;
import specs.ResponseSpecs;

public class UserSteps {
    public static CreateAccountResponse createAccount(User user) {
        return new CrudRequester(RequestSpecs.authAsUser(user.getRequest().getUsername(), user.getRequest().getPassword()),
                Endpoint.ACCOUNTS,
                ResponseSpecs.entityWasCreated())
                .post(null)
                .extract()
                .as(CreateAccountResponse.class);
    }

    public static double getBalance(User user, CreateAccountResponse account) {
        double balance = -1;

        //Getting accounts info before the deposit
        GetAccountsResponse[] accountsArray = new ValidatedCrudRequester<GetAccountsResponse>(
                RequestSpecs.authAsUser(
                        user.getRequest().getUsername(),
                        user.getRequest().getPassword()),
                Endpoint.CUSTOMER_ACCOUNTS,
                ResponseSpecs.requestReturnsOK())
                .getAll();

        //getting the balance
        for (GetAccountsResponse a : accountsArray) {
            if (a.getId() == account.getId()) {
                balance = a.getBalance();
                break;
            }
        }

        if (balance == -1) {
            throw new RuntimeException("Account with id " + account.getId() + " not found");
        }

        return balance;
    }

    public static <T extends BaseModel> T depositMoney(
            User user,
            CreateAccountResponse account,
            double amount,
            ResponseSpecification spec,
            Class<T> responseClass) {
        //preparing request
        DepositMoneyRequest body = DepositMoneyRequest.builder()
                .id(account.getId())
                .balance(amount)
                .build();

        if (responseClass != null) {
            //depositing
            return new ValidatedCrudRequester<T>(
                RequestSpecs.authAsUser(user.getRequest().getUsername(), user.getRequest().getPassword()),
                Endpoint.DEPOSIT,
                spec)
                .post(body);
        } else {
             new CrudRequester(
                    RequestSpecs.authAsUser(user.getRequest().getUsername(), user.getRequest().getPassword()),
                    Endpoint.DEPOSIT,
                    spec)
                    .post(body);
             return null;
        }
    }

    public static void depositMoneyWithInvalidId(
            User user,
            int invalidAccountId,
            double amount,
            ResponseSpecification spec) {
        DepositMoneyRequest body = DepositMoneyRequest.builder()
                .id(invalidAccountId)
                .balance(amount)
                .build();

        new CrudRequester(
                RequestSpecs.authAsUser(user.getRequest().getUsername(), user.getRequest().getPassword()),
                Endpoint.DEPOSIT,
                spec)
                .post(body);
    }

    public static <T extends BaseModel> T transferMoney(
            User user,
            CreateAccountResponse senderAccountId,
            CreateAccountResponse receiverAccountId,
            double amount,
            ResponseSpecification spec,
            Class<T> responseClass) {
        TransferRequest body = TransferRequest.builder()
                .senderAccountId(senderAccountId.getId())
                .receiverAccountId(receiverAccountId.getId())
                .amount(amount)
                .build();

        if (responseClass != null) {
            return new ValidatedCrudRequester<T>(
                    RequestSpecs.authAsUser(user.getRequest().getUsername(), user.getRequest().getPassword()),
                    Endpoint.TRANSFER,
                    spec)
                    .post(body);
        } else {
            new CrudRequester(
                    RequestSpecs.authAsUser(user.getRequest().getUsername(), user.getRequest().getPassword()),
                    Endpoint.TRANSFER,
                    spec)
                    .post(body);
            return null;
        }
    }

    public static <T extends BaseModel> T updateProfile(
            User user,
            String newName,
            ResponseSpecification spec,
            Class<T> responseClass) {
        UpdateProfileRequest body = UpdateProfileRequest.builder()
                .name(newName)
                .build();

        if (responseClass != null) {
            return new ValidatedCrudRequester<T>(
                    RequestSpecs.authAsUser(user.getRequest().getUsername(), user.getRequest().getPassword()),
                    Endpoint.CUSTOMER_PROFILE,
                    spec)
                    .update(body);
        } else {
            new CrudRequester( RequestSpecs.authAsUser(user.getRequest().getUsername(), user.getRequest().getPassword()),
                    Endpoint.CUSTOMER_PROFILE,
                    spec)
                    .update(body);
            return null;
        }
    }
}