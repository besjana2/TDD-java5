
package com.banking;

public class TransferService {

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

        if (accountService.accountExists(fromAccount)
                && accountService.accountExists(toAccount)
                && accountService.getBalance(fromAccount) >= amount) {

            accountService.withdraw(fromAccount, amount);
            accountService.deposit(toAccount, amount);

            return "SUCCESS";
        }

        return null;
    }
}
