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

    public String transfer(Long fromAccount, Long toAccount, double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                    "Shuma duhet te jete me e madhe se zero dhe e fundme.");
        }

        if (!accountService.accountExists(fromAccount)) {
            throw new IllegalArgumentException(
                    "Llogaria burimore nuk ekziston.");
        }

        if (!accountService.accountExists(toAccount)) {
            throw new IllegalArgumentException(
                    "Llogaria destinacion nuk ekziston.");
        }

        if (accountService.getBalance(fromAccount) < amount) {
            throw new IllegalStateException(
                    "Bilanc i pamjaftueshem.");
        }

        accountService.withdraw(fromAccount, amount);
        accountService.deposit(toAccount, amount);

        notificationService.sendNotification(
                fromAccount,
                "Transferimi i " + amount
                        + " ne llogarine " + toAccount
                        + " u krye me sukses.");

        return "Transferimi u krye me sukses.";
    }
}