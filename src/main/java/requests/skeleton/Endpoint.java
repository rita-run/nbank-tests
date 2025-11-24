package requests.skeleton;

import lombok.AllArgsConstructor;
import lombok.Getter;
import models.*;

@Getter
@AllArgsConstructor
public enum Endpoint {
    ADMIN_USER(
            "/admin/users",
            CreateUserRequest.class,
            CreateUserResponse.class,
            CreateUserResponse[].class
    ),

    DELETE_USER(
            "/admin/users",
            DeleteUserRequest.class,
            DeleteUserResponse.class,
            DeleteUserResponse[].class
    ),

    ACCOUNTS(
            "/accounts",
            BaseModel.class,
            CreateAccountResponse.class,
            CreateAccountResponse[].class
    ),

    LOGIN(
            "/auth/login",
            LoginUserRequest.class,
            LoginUserResponse.class,
            LoginUserResponse[].class
    ),

    DEPOSIT(
            "/accounts/deposit",
            DepositMoneyRequest.class,
            DepositMoneyResponse.class,
            DepositMoneyResponse[].class
    ),

    TRANSFER(
            "/accounts/transfer",
            TransferRequest.class,
            TransferResponse.class,
            TransferResponse[].class
    ),

    CUSTOMER_ACCOUNTS(
            "/customer/accounts",
            GetAccountsRequest.class,
            GetAccountsResponse.class,
            GetAccountsResponse[].class
    ),

    CUSTOMER_PROFILE(
            "/customer/profile",
            UpdateProfileRequest.class,
            UpdateProfileResponse.class,
            UpdateProfileResponse[].class
    );

    private final String url;
    private final Class<? extends BaseModel> requestModel;
    private final Class<? extends BaseModel> responseModel;
    private final Class<? extends BaseModel[]> responseArrayModel;
}
