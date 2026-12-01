
package com.banking;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/**
 * Transferon para mes dy llogarive sipas 7 rregullave:
 * 1-4 validimet, 5 tërheqja, 6 depozita, 7 njoftimi pas suksesit.
 */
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

        Optional<String> rejection = validate(fromAccount, toAccount, amount);
        if (rejection.isPresent()) {
            return rejection.get();
        }

        try {
            accountService.withdraw(fromAccount, amount);    // rregulli 5
        } catch (RuntimeException e) {
            return TransferResult.TRANSFER_FAILED;           // asgjë nuk ka lëvizur
        }
        try {
            accountService.deposit(toAccount, amount);       // rregulli 6
        } catch (RuntimeException e) {
            accountService.deposit(fromAccount, amount);     // kompensim: paratë kthehen te burimi
            return TransferResult.TRANSFER_FAILED;
        }
        notifyAccounts(fromAccount, toAccount, amount);      // rregulli 7
        return TransferResult.SUCCESS;
    }

    // Rregullat 1-4: kthen arsyen e refuzimit, ose bosh kur transferi lejohet.
    private Optional<String> validate(Long fromAccount, Long toAccount, double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            return Optional.of(TransferResult.INVALID_AMOUNT);
        }
        if (Objects.equals(fromAccount, toAccount)) {
            return Optional.of(TransferResult.SAME_ACCOUNT);
        }
        if (!accountService.accountExists(fromAccount)) {
            return Optional.of(TransferResult.SOURCE_ACCOUNT_NOT_FOUND);
        }
        if (!accountService.accountExists(toAccount)) {
            return Optional.of(TransferResult.DESTINATION_ACCOUNT_NOT_FOUND);
        }
        if (accountService.getBalance(fromAccount) < amount) {
            return Optional.of(TransferResult.INSUFFICIENT_FUNDS);
        }
        return Optional.empty();
    }

    private void notifyAccounts(Long fromAccount, Long toAccount, double amount) {
        notifySafely(fromAccount,
                String.format(Locale.ROOT, "%.2f EUR u dërguan te llogaria %d.", amount, toAccount));
        notifySafely(toAccount,
                String.format(Locale.ROOT, "%.2f EUR u pranuan nga llogaria %d.", amount, fromAccount));
    }

    // Transferi është kryer tashmë; një njoftim që dështon nuk e kthen mbrapsht.
    private void notifySafely(Long accountId, String message) {
        try {
            notificationService.sendNotification(accountId, message);
        } catch (RuntimeException e) {
            // njoftimi humbet, paratë jo
        }
    }
}
