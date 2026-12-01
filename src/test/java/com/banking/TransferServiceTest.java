
package com.banking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    private static final Long SOURCE = 1L;
    private static final Long DESTINATION = 2L;

    @Mock
    private AccountService accountService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private TransferService transferService;

    // Arrange i përbashkët: të dyja llogaritë ekzistojnë, burimi ka bilancin e dhënë.
    private void givenAccountsExistAndSourceBalanceIs(double balance) {
        when(accountService.accountExists(SOURCE)).thenReturn(true);
        when(accountService.accountExists(DESTINATION)).thenReturn(true);
        when(accountService.getBalance(SOURCE)).thenReturn(balance);
    }

    // ---------- Shembulli i profesoreshës (i pandryshuar) ----------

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

    // ---------- Rregullat 5 dhe 6: tërheqja, pastaj depozita ----------

    @Test
    @DisplayName("rregullat 5-6: paratë tërhiqen nga burimi para se të depozitohen te destinacioni")
    void shouldWithdrawFromSourceBeforeDepositingToDestination() {
        // Arrange
        givenAccountsExistAndSourceBalanceIs(500.0);

        // Act
        transferService.transfer(SOURCE, DESTINATION, 200.0);

        // Assert
        InOrder inOrder = inOrder(accountService);
        inOrder.verify(accountService).withdraw(SOURCE, 200.0);
        inOrder.verify(accountService).deposit(DESTINATION, 200.0);
    }
}
