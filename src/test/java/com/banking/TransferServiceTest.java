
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

    @Mock
    private AccountService accountService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private TransferService transferService;

    @Test
    void shouldTransferMoneySuccessfully() {
        givenExistingAccountsWithBalance(500.0);

        String result = transferService.transfer(1L, 2L, 200.0);

        assertEquals("SUCCESS", result);
        verify(accountService).withdraw(1L, 200.0);
        verify(accountService).deposit(2L, 200.0);
        verify(notificationService).sendNotification(eq(2L), anyString());
    }

    @Test
    void shouldRejectAnAmountThatIsNotGreaterThanZero() {
        assertThrows(IllegalArgumentException.class,
                () -> transferService.transfer(1L, 2L, 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> transferService.transfer(1L, 2L, -1.0));

        verifyNoInteractions(accountService, notificationService);
    }

    @Test
    void shouldRejectWhenSourceAccountDoesNotExist() {
        when(accountService.accountExists(1L)).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> transferService.transfer(1L, 2L, 100.0));

        verify(accountService, never()).withdraw(anyLong(), anyDouble());
        verifyNoInteractions(notificationService);
    }

    @Test
    void shouldRejectWhenDestinationAccountDoesNotExist() {
        when(accountService.accountExists(1L)).thenReturn(true);
        when(accountService.accountExists(2L)).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> transferService.transfer(1L, 2L, 100.0));

        verify(accountService, never()).withdraw(anyLong(), anyDouble());
        verifyNoInteractions(notificationService);
    }

    @Test
    void shouldRejectWhenSourceAccountHasInsufficientBalance() {
        givenExistingAccountsWithBalance(99.0);

        assertThrows(IllegalStateException.class,
                () -> transferService.transfer(1L, 2L, 100.0));

        verify(accountService, never()).withdraw(anyLong(), anyDouble());
        verify(accountService, never()).deposit(anyLong(), anyDouble());
        verifyNoInteractions(notificationService);
    }

    private void givenExistingAccountsWithBalance(double balance) {
        when(accountService.accountExists(1L)).thenReturn(true);
        when(accountService.accountExists(2L)).thenReturn(true);
        when(accountService.getBalance(1L)).thenReturn(balance);
    }
}
