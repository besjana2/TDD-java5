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

        // 1. Shuma duhet të jetë > 0
        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero");
        }

        // 2. Llogaria burimore duhet të ekzistojë
        if (!accountService.accountExists(fromAccount)) {
            throw new IllegalArgumentException(
                    "Source account does not exist");
        }

        // 3. Llogaria destinacion duhet të ekzistojë
        if (!accountService.accountExists(toAccount)) {
            throw new IllegalArgumentException(
                    "Destination account does not exist");
        }

        // 4. Bilanc i mjaftueshëm
        if (accountService.getBalance(fromAccount) < amount) {
            throw new IllegalStateException(
                    "Insufficient balance");
        }

        // 5. Tërhiqen paratë
        accountService.withdraw(fromAccount, amount);

        // 6. Depozitohen paratë
        accountService.deposit(toAccount, amount);

        // 7. Dërgohet njoftimi
        notificationService.sendNotification(
                toAccount,
                "Transfer successful");

        return "SUCCESS";
    }
}