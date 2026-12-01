
package com.banking;

public class TransferService {

    private static final String SUCCESS = "SUCCESS";
    private static final String INVALID_AMOUNT = "INVALID_AMOUNT";
    private static final String SOURCE_ACCOUNT_NOT_FOUND = "SOURCE_ACCOUNT_NOT_FOUND";
    private static final String DESTINATION_ACCOUNT_NOT_FOUND = "DESTINATION_ACCOUNT_NOT_FOUND";

    private final AccountService accountService;
    private final NotificationService notificationService;

    public TransferService(
            AccountService accountService,
            NotificationService notificationService) {

        this.accountService = accountService;
        this.notificationService = notificationService;
    }

    public String transfer(
            Long fromAccount,
            Long toAccount,
            double amount) {

        if (amount <= 0) {
            return INVALID_AMOUNT;
        }

        if (!accountService.accountExists(fromAccount)) {
            return SOURCE_ACCOUNT_NOT_FOUND;
        }

        if (!accountService.accountExists(toAccount)) {
            return DESTINATION_ACCOUNT_NOT_FOUND;
        }

        if (!canTransfer(fromAccount, toAccount, amount)) {
            return null;
        }

        accountService.withdraw(fromAccount, amount);
        accountService.deposit(toAccount, amount);

        return SUCCESS;
    }

    private boolean canTransfer(
            Long fromAccount,
            Long toAccount,
            double amount) {

        return accountService.accountExists(fromAccount)
                && accountService.accountExists(toAccount)
                && accountService.getBalance(fromAccount) >= amount;
    }
}
