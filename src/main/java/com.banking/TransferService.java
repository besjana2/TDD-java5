
package com.banking;

public class TransferService {

    private static final String SUCCESS = "SUCCESS";
    private static final String INVALID_AMOUNT = "INVALID_AMOUNT";
    private static final String SOURCE_ACCOUNT_NOT_FOUND = "SOURCE_ACCOUNT_NOT_FOUND";
    private static final String DESTINATION_ACCOUNT_NOT_FOUND = "DESTINATION_ACCOUNT_NOT_FOUND";
    private static final String INSUFFICIENT_BALANCE = "INSUFFICIENT_BALANCE";
    private static final String TRANSFER_NOTIFICATION = "Transfer completed successfully";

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

        if (!hasSufficientBalance(fromAccount, amount)) {
            return INSUFFICIENT_BALANCE;
        }

        accountService.withdraw(fromAccount, amount);
        accountService.deposit(toAccount, amount);

        notificationService.sendNotification(fromAccount, TRANSFER_NOTIFICATION);

        return SUCCESS;
    }

    private boolean hasSufficientBalance(
            Long fromAccount,
            double amount) {

        return accountService.getBalance(fromAccount) >= amount;
    }
}
