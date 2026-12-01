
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
class TransferServiceAccountTest {

    @Mock
    private AccountService accountService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private TransferService transferService;

    @Test
    void shouldRejectTransferWhenSourceAccountDoesNotExist() {

        // Arrange
        when(accountService.accountExists(1L))
                .thenReturn(false);

        // Act
        String result =
                transferService.transfer(1L, 2L, 200.0);

        // Assert
        assertEquals("SOURCE_ACCOUNT_NOT_FOUND", result);

        verify(accountService, never()).withdraw(anyLong(), anyDouble());
        verify(accountService, never()).deposit(anyLong(), anyDouble());
        verifyNoInteractions(notificationService);
    }

    @Test
    void shouldRejectTransferWhenDestinationAccountDoesNotExist() {

        // Arrange
        when(accountService.accountExists(1L))
                .thenReturn(true);

        when(accountService.accountExists(2L))
                .thenReturn(false);

        // Act
        String result =
                transferService.transfer(1L, 2L, 200.0);

        // Assert
        assertEquals("DESTINATION_ACCOUNT_NOT_FOUND", result);

        verify(accountService, never()).withdraw(anyLong(), anyDouble());
        verify(accountService, never()).deposit(anyLong(), anyDouble());
        verifyNoInteractions(notificationService);
    }
}
