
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

        if (!(amount > 0)) {
            throw new IllegalArgumentException("Transfer amount must be greater than zero");
        }

        if (!accountService.accountExists(fromAccount)) {
            throw new IllegalArgumentException("Source account does not exist");
        }

        if (!accountService.accountExists(toAccount)) {
            throw new IllegalArgumentException("Destination account does not exist");
        }

        if (accountService.getBalance(fromAccount) < amount) {
            throw new IllegalStateException("Insufficient balance");
        }

        accountService.withdraw(fromAccount, amount);
        accountService.deposit(toAccount, amount);
        notificationService.sendNotification(
                toAccount,
                "Transfer of " + amount + " received from account " + fromAccount);

        return "SUCCESS";
    }
}
