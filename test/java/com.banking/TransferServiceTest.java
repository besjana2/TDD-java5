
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

        // Arrange
        when(accountService.accountExists(1L))
                .thenReturn(true);

        when(accountService.accountExists(2L))
                .thenReturn(true);

        when(accountService.getBalance(1L))
                .thenReturn(500.0);

        // Act
        String result =
                transferService.transfer(1L, 2L, 200.0);

        // Assert
        assertEquals("SUCCESS", result);

        verify(accountService).withdraw(1L, 200.0);
        verify(accountService).deposit(2L, 200.0);
    }
}
