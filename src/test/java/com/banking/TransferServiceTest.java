
package com.banking;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    private static final Long SOURCE_ACCOUNT_ID = 1L;
    private static final Long DESTINATION_ACCOUNT_ID = 2L;
    private static final double TRANSFER_AMOUNT = 200.0;

    @Mock
    private AccountService accountService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private TransferService transferService;

    @Test
    void shouldTransferMoneySuccessfully() {
        givenExistingAccountsWithBalance(500.0);

        String result = transferService.transfer(
                SOURCE_ACCOUNT_ID, DESTINATION_ACCOUNT_ID, TRANSFER_AMOUNT);

        assertEquals("SUCCESS", result);
        verify(accountService).withdraw(SOURCE_ACCOUNT_ID, TRANSFER_AMOUNT);
        verify(accountService).deposit(DESTINATION_ACCOUNT_ID, TRANSFER_AMOUNT);
        verify(notificationService).sendNotification(eq(DESTINATION_ACCOUNT_ID), anyString());
    }

    @Test
    void shouldRejectAnAmountThatIsNotGreaterThanZero() {
        assertThrows(IllegalArgumentException.class,
                () -> transferService.transfer(SOURCE_ACCOUNT_ID, DESTINATION_ACCOUNT_ID, 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> transferService.transfer(SOURCE_ACCOUNT_ID, DESTINATION_ACCOUNT_ID, -1.0));

        verifyNoInteractions(accountService, notificationService);
    }

    @Test
    void shouldRejectWhenSourceAccountDoesNotExist() {
        when(accountService.accountExists(SOURCE_ACCOUNT_ID)).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> transferService.transfer(SOURCE_ACCOUNT_ID, DESTINATION_ACCOUNT_ID, 100.0));

        verify(accountService, never()).withdraw(anyLong(), anyDouble());
        verifyNoInteractions(notificationService);
    }

    @Test
    void shouldRejectWhenDestinationAccountDoesNotExist() {
        when(accountService.accountExists(SOURCE_ACCOUNT_ID)).thenReturn(true);
        when(accountService.accountExists(DESTINATION_ACCOUNT_ID)).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> transferService.transfer(SOURCE_ACCOUNT_ID, DESTINATION_ACCOUNT_ID, 100.0));

        verify(accountService, never()).withdraw(anyLong(), anyDouble());
        verifyNoInteractions(notificationService);
    }

    @Test
    void shouldRejectWhenSourceAccountHasInsufficientBalance() {
        givenExistingAccountsWithBalance(99.0);

        assertThrows(IllegalStateException.class,
                () -> transferService.transfer(SOURCE_ACCOUNT_ID, DESTINATION_ACCOUNT_ID, 100.0));

        verify(accountService, never()).withdraw(anyLong(), anyDouble());
        verify(accountService, never()).deposit(anyLong(), anyDouble());
        verifyNoInteractions(notificationService);
    }

    private void givenExistingAccountsWithBalance(double balance) {
        when(accountService.accountExists(SOURCE_ACCOUNT_ID)).thenReturn(true);
        when(accountService.accountExists(DESTINATION_ACCOUNT_ID)).thenReturn(true);
        when(accountService.getBalance(SOURCE_ACCOUNT_ID)).thenReturn(balance);
    }
}
