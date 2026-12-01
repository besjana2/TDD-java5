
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

        validateTransfer(fromAccount, toAccount, amount);

        accountService.withdraw(fromAccount, amount);
        accountService.deposit(toAccount, amount);
        notificationService.sendNotification(
                toAccount,
                "Transfer of " + amount + " received from account " + fromAccount);

        return "SUCCESS";
    }

    private void validateTransfer(Long fromAccount, Long toAccount, double amount) {
        validateAmount(amount);
        validateAccountExists(fromAccount, "Source");
        validateAccountExists(toAccount, "Destination");
        validateBalance(fromAccount, amount);
    }

    private void validateAmount(double amount) {
        if (!(amount > 0)) {
            throw new IllegalArgumentException("Transfer amount must be greater than zero");
        }
    }

    private void validateAccountExists(Long accountId, String accountRole) {
        if (!accountService.accountExists(accountId)) {
            throw new IllegalArgumentException(accountRole + " account does not exist");
        }
    }

    private void validateBalance(Long accountId, double amount) {
        if (accountService.getBalance(accountId) < amount) {
            throw new IllegalStateException("Insufficient balance");
        }
    }
}
