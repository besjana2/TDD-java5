package com.banking;

public class TransferService {

    // REFACTOR: kodet e rezultatit si konstante te emertuara (pa "magic strings").
    public static final String SUCCESS = "SUCCESS";
    public static final String INVALID_AMOUNT = "INVALID_AMOUNT";
    public static final String SOURCE_NOT_FOUND = "SOURCE_NOT_FOUND";
    public static final String DESTINATION_NOT_FOUND = "DESTINATION_NOT_FOUND";
    public static final String INSUFFICIENT_FUNDS = "INSUFFICIENT_FUNDS";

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

        // Rregulla 1: Shuma duhet te jete me e madhe se zero.
        if (amount <= 0) {
            return INVALID_AMOUNT;
        }

        // Rregulla 2: Llogaria burimore duhet te ekzistoje.
        if (!accountService.accountExists(fromAccount)) {
            return SOURCE_NOT_FOUND;
        }

        // Rregulla 3: Llogaria destinacion duhet te ekzistoje.
        if (!accountService.accountExists(toAccount)) {
            return DESTINATION_NOT_FOUND;
        }

        // Rregulla 4: Duhet te kete bilanc te mjaftueshem.
        if (accountService.getBalance(fromAccount) < amount) {
            return INSUFFICIENT_FUNDS;
        }

        // Rregulla 5: Terhiqen parate nga llogaria burimore.
        accountService.withdraw(fromAccount, amount);

        // Rregulla 6: Depozitohen parate ne llogarine destinacion.
        accountService.deposit(toAccount, amount);

        // Rregulla 7: Pas transferimit te suksesshem dergohet njoftimi.
        notificationService.sendNotification(
                fromAccount,
                "Transferim i suksesshem prej " + amount + " te llogaria " + toAccount);

        return SUCCESS;
    }
}
