package helpers;

import models.GetAccountsResponse;
import static org.assertj.core.api.Assertions.fail;

public class AccountHelper {
    public static double getBalanceByAccountId(GetAccountsResponse[] accounts, int accountId) {
        for (GetAccountsResponse account : accounts) {
            if (account.getId() == accountId) {
                return account.getBalance();
            }
        }

        fail("Account with id " + accountId + " not found");
        return 0;
    }

    public static int getNonExistingAccountId() {
        return Integer.MAX_VALUE;
    }
}