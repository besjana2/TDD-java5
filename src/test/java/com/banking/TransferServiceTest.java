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
        verify(notificationService)
        .sendNotification(
                2L,
                "Transfer successful");
    }

    @Test
void shouldThrowExceptionWhenAmountIsZero() {

    assertThrows(
            IllegalArgumentException.class,
            () -> transferService.transfer(
                    1L,
                    2L,
                    0.0));
}

@Test
void shouldThrowExceptionWhenSourceAccountDoesNotExist() {

    when(accountService.accountExists(1L))
            .thenReturn(false);

    assertThrows(
            IllegalArgumentException.class,
            () -> transferService.transfer(
                    1L,
                    2L,
                    100.0));
}

@Test
void shouldThrowExceptionWhenDestinationAccountDoesNotExist() {

    when(accountService.accountExists(1L))
            .thenReturn(true);

    when(accountService.accountExists(2L))
            .thenReturn(false);

    assertThrows(
            IllegalArgumentException.class,
            () -> transferService.transfer(
                    1L,
                    2L,
                    100.0));
}

@Test
void shouldThrowExceptionWhenBalanceIsInsufficient() {

    when(accountService.accountExists(1L))
            .thenReturn(true);

    when(accountService.accountExists(2L))
            .thenReturn(true);

    when(accountService.getBalance(1L))
            .thenReturn(50.0);

    assertThrows(
            IllegalStateException.class,
            () -> transferService.transfer(
                    1L,
                    2L,
                    100.0));
}
}
