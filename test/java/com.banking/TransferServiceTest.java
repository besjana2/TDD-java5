package com.banking;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/*
 * Teste per TransferService, ndertuar me qasjen TDD (RED -> GREEN -> REFACTOR).
 * Perdoret patterni Arrange - Act - Assert dhe mocks (Mockito), njesoj si ne
 * testin fillestar te dhene. Cdo test mbulon nje nga 7 rregullat e kerkuara:
 *
 *   1. Shuma duhet te jete me e madhe se zero.
 *   2. Llogaria burimore duhet te ekzistoje.
 *   3. Llogaria destinacion duhet te ekzistoje.
 *   4. Duhet te kete bilanc te mjaftueshem.
 *   5. Duhet te terhiqen parate nga llogaria burimore.
 *   6. Duhet te depozitohen parate ne llogarine destinacion.
 *   7. Pas transferimit te suksesshem dergohet njoftimi.
 */
@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private AccountService accountService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private TransferService transferService;

    // Rregullat 5 & 6: nje transfer i vlefshem terheq nga burimi dhe depoziton te destinacioni.
    @Test
    void shouldTransferMoneySuccessfully() {

        // Arrange
        when(accountService.accountExists(1L)).thenReturn(true);
        when(accountService.accountExists(2L)).thenReturn(true);
        when(accountService.getBalance(1L)).thenReturn(500.0);

        // Act
        String result = transferService.transfer(1L, 2L, 200.0);

        // Assert
        assertEquals("SUCCESS", result);
        verify(accountService).withdraw(1L, 200.0);   // Rregulla 5
        verify(accountService).deposit(2L, 200.0);     // Rregulla 6
    }

    // Rregulla 1: shuma = 0 nuk lejohet (kufiri: shuma duhet te jete > 0).
    @Test
    void shouldFailWhenAmountIsZero() {

        // Act
        String result = transferService.transfer(1L, 2L, 0.0);

        // Assert
        assertEquals("INVALID_AMOUNT", result);
        verify(accountService, never()).withdraw(anyLong(), anyDouble());
        verify(accountService, never()).deposit(anyLong(), anyDouble());
        verify(notificationService, never()).sendNotification(anyLong(), anyString());
    }

    // Rregulla 1: shuma negative nuk lejohet.
    @Test
    void shouldFailWhenAmountIsNegative() {

        // Act
        String result = transferService.transfer(1L, 2L, -50.0);

        // Assert
        assertEquals("INVALID_AMOUNT", result);
        verify(accountService, never()).withdraw(anyLong(), anyDouble());
        verify(accountService, never()).deposit(anyLong(), anyDouble());
    }

    // Rregulla 2: llogaria burimore nuk ekziston.
    @Test
    void shouldFailWhenSourceAccountDoesNotExist() {

        // Arrange
        when(accountService.accountExists(1L)).thenReturn(false);

        // Act
        String result = transferService.transfer(1L, 2L, 200.0);

        // Assert
        assertEquals("SOURCE_NOT_FOUND", result);
        verify(accountService, never()).withdraw(anyLong(), anyDouble());
        verify(accountService, never()).deposit(anyLong(), anyDouble());
        verify(notificationService, never()).sendNotification(anyLong(), anyString());
    }

    // Rregulla 3: llogaria destinacion nuk ekziston.
    @Test
    void shouldFailWhenDestinationAccountDoesNotExist() {

        // Arrange
        when(accountService.accountExists(1L)).thenReturn(true);
        when(accountService.accountExists(2L)).thenReturn(false);

        // Act
        String result = transferService.transfer(1L, 2L, 200.0);

        // Assert
        assertEquals("DESTINATION_NOT_FOUND", result);
        verify(accountService, never()).withdraw(anyLong(), anyDouble());
        verify(accountService, never()).deposit(anyLong(), anyDouble());
    }

    // Rregulla 4: bilanc i pamjaftueshem (balanci 100 < shuma 200).
    @Test
    void shouldFailWhenBalanceIsInsufficient() {

        // Arrange
        when(accountService.accountExists(1L)).thenReturn(true);
        when(accountService.accountExists(2L)).thenReturn(true);
        when(accountService.getBalance(1L)).thenReturn(100.0);

        // Act
        String result = transferService.transfer(1L, 2L, 200.0);

        // Assert
        assertEquals("INSUFFICIENT_FUNDS", result);
        verify(accountService, never()).withdraw(anyLong(), anyDouble());
        verify(accountService, never()).deposit(anyLong(), anyDouble());
        verify(notificationService, never()).sendNotification(anyLong(), anyString());
    }

    // Rregulla 4 (kufiri): balanci = shuma duhet te lejohet (balanc i mjaftueshem).
    @Test
    void shouldTransferWhenBalanceEqualsAmount() {

        // Arrange
        when(accountService.accountExists(1L)).thenReturn(true);
        when(accountService.accountExists(2L)).thenReturn(true);
        when(accountService.getBalance(1L)).thenReturn(200.0);

        // Act
        String result = transferService.transfer(1L, 2L, 200.0);

        // Assert
        assertEquals("SUCCESS", result);
        verify(accountService).withdraw(1L, 200.0);
        verify(accountService).deposit(2L, 200.0);
    }

    // Rregulla 7: pas nje transferimi te suksesshem dergohet njoftimi.
    @Test
    void shouldSendNotificationAfterSuccessfulTransfer() {

        // Arrange
        when(accountService.accountExists(1L)).thenReturn(true);
        when(accountService.accountExists(2L)).thenReturn(true);
        when(accountService.getBalance(1L)).thenReturn(500.0);

        // Act
        String result = transferService.transfer(1L, 2L, 200.0);

        // Assert
        assertEquals("SUCCESS", result);
        verify(notificationService).sendNotification(eq(1L), anyString());
    }
}
