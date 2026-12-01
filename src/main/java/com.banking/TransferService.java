
package com.banking;

public class TransferService {

    private static final String SUCCESS = "SUCCESS";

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
