
package com.banking;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceBalanceTest {

    @Mock
    private AccountService accountService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private TransferService transferService;

    @Test
    void shouldRejectTransferWhenBalanceIsInsufficient() {

        // Arrange
        when(accountService.accountExists(1L))
                .thenReturn(true);

        when(accountService.accountExists(2L))
                .thenReturn(true);

        when(accountService.getBalance(1L))
                .thenReturn(100.0);

        // Act
        String result =
                transferService.transfer(1L, 2L, 200.0);

        // Assert
        assertEquals("INSUFFICIENT_BALANCE", result);

        verify(accountService, never()).withdraw(anyLong(), anyDouble());
        verify(accountService, never()).deposit(anyLong(), anyDouble());
        verifyNoInteractions(notificationService);
    }

    @Test
    void shouldTransferWhenBalanceEqualsAmount() {

        // Arrange
        when(accountService.accountExists(1L))
                .thenReturn(true);

        when(accountService.accountExists(2L))
                .thenReturn(true);

        when(accountService.getBalance(1L))
                .thenReturn(200.0);

        // Act
        String result =
                transferService.transfer(1L, 2L, 200.0);

        // Assert
        assertEquals("SUCCESS", result);

        verify(accountService).withdraw(1L, 200.0);
        verify(accountService).deposit(2L, 200.0);
    }
}
