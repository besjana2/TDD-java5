
package com.banking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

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

    // Assert i përbashkët për çdo transfer të refuzuar: asnjë lëvizje parash, asnjë njoftim.
    private void assertNothingWasMoved() {
        verify(accountService, never()).withdraw(anyLong(), anyDouble());
        verify(accountService, never()).deposit(anyLong(), anyDouble());
        verifyNoInteractions(notificationService);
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

    // ---------- Rregulli 1: shuma duhet të jetë më e madhe se zero ----------

    @ParameterizedTest(name = "rregulli 1: refuzohet shuma {0}")
    @ValueSource(doubles = {0.0, -0.01, -100.0, Double.NaN, Double.POSITIVE_INFINITY})
    void shouldRejectInvalidAmount(double amount) {
        // Arrange: nuk nevojitet, shuma kontrollohet para çdo gjëje tjetër

        // Act
        String result = transferService.transfer(SOURCE, DESTINATION, amount);

        // Assert
        assertEquals(TransferResult.INVALID_AMOUNT, result);
        assertNothingWasMoved();
    }

    @Test
    @DisplayName("rregulli 1 (kufiri): shuma më e vogël pozitive, 0.01, pranohet")
    void shouldAcceptSmallestPositiveAmount() {
        // Arrange
        givenAccountsExistAndSourceBalanceIs(500.0);

        // Act
        String result = transferService.transfer(SOURCE, DESTINATION, 0.01);

        // Assert
        assertEquals(TransferResult.SUCCESS, result);
    }

    @Test
    @DisplayName("refuzohet transferi nga një llogari te vetja")
    void shouldRejectTransferToSameAccount() {
        // Arrange: nuk nevojitet

        // Act
        String result = transferService.transfer(SOURCE, SOURCE, 100.0);

        // Assert
        assertEquals(TransferResult.SAME_ACCOUNT, result);
        assertNothingWasMoved();
    }

    // ---------- Rregullat 2 dhe 3: të dyja llogaritë duhet të ekzistojnë ----------

    @Test
    @DisplayName("rregulli 2: llogaria burimore duhet të ekzistojë")
    void shouldRejectWhenSourceAccountDoesNotExist() {
        // Arrange
        when(accountService.accountExists(SOURCE)).thenReturn(false);

        // Act
        String result = transferService.transfer(SOURCE, DESTINATION, 100.0);

        // Assert
        assertEquals(TransferResult.SOURCE_ACCOUNT_NOT_FOUND, result);
        assertNothingWasMoved();
    }

    @Test
    @DisplayName("rregulli 3: llogaria destinacion duhet të ekzistojë")
    void shouldRejectWhenDestinationAccountDoesNotExist() {
        // Arrange
        when(accountService.accountExists(SOURCE)).thenReturn(true);
        when(accountService.accountExists(DESTINATION)).thenReturn(false);

        // Act
        String result = transferService.transfer(SOURCE, DESTINATION, 100.0);

        // Assert
        assertEquals(TransferResult.DESTINATION_ACCOUNT_NOT_FOUND, result);
        assertNothingWasMoved();
    }

    // ---------- Rregulli 4: bilanci duhet të mjaftojë ----------

    @Test
    @DisplayName("rregulli 4: refuzohet kur bilanci është 0.01 më pak se shuma")
    void shouldRejectWhenBalanceIsInsufficient() {
        // Arrange
        givenAccountsExistAndSourceBalanceIs(199.99);

        // Act
        String result = transferService.transfer(SOURCE, DESTINATION, 200.0);

        // Assert
        assertEquals(TransferResult.INSUFFICIENT_FUNDS, result);
        assertNothingWasMoved();
    }

    @Test
    @DisplayName("rregulli 4 (kufiri): pranohet kur bilanci është saktësisht sa shuma")
    void shouldAcceptWhenBalanceEqualsAmount() {
        // Arrange
        givenAccountsExistAndSourceBalanceIs(200.0);

        // Act
        String result = transferService.transfer(SOURCE, DESTINATION, 200.0);

        // Assert
        assertEquals(TransferResult.SUCCESS, result);
        verify(accountService).withdraw(SOURCE, 200.0);
    }

    // ---------- Rregulli 7: njoftimi pas transferit të suksesshëm ----------

    @Test
    @DisplayName("rregulli 7: pas transferit njoftohen të dyja llogaritë")
    void shouldNotifyBothAccountsAfterSuccessfulTransfer() {
        // Arrange
        givenAccountsExistAndSourceBalanceIs(500.0);

        // Act
        transferService.transfer(SOURCE, DESTINATION, 200.0);

        // Assert
        verify(notificationService).sendNotification(SOURCE, "200.00 EUR u dërguan te llogaria 2.");
        verify(notificationService).sendNotification(DESTINATION, "200.00 EUR u pranuan nga llogaria 1.");
    }

    @Test
    @DisplayName("rregulli 7: njoftimi dërgohet vetëm pasi paratë janë depozituar")
    void shouldNotifyOnlyAfterDeposit() {
        // Arrange
        givenAccountsExistAndSourceBalanceIs(500.0);

        // Act
        transferService.transfer(SOURCE, DESTINATION, 200.0);

        // Assert
        InOrder inOrder = inOrder(accountService, notificationService);
        inOrder.verify(accountService).withdraw(SOURCE, 200.0);
        inOrder.verify(accountService).deposit(DESTINATION, 200.0);
        inOrder.verify(notificationService, times(2)).sendNotification(anyLong(), anyString());
    }

    // ---------- Sisteme të shpërndara: shërbimet në rrjet mund të dështojnë ----------

    @Test
    @DisplayName("nëse tërheqja dështon, depozita nuk bëhet dhe askush nuk njoftohet")
    void shouldFailSafelyWhenWithdrawFails() {
        // Arrange
        givenAccountsExistAndSourceBalanceIs(500.0);
        doThrow(new RuntimeException("shërbimi i llogarive nuk përgjigjet"))
                .when(accountService).withdraw(SOURCE, 200.0);

        // Act
        String result = transferService.transfer(SOURCE, DESTINATION, 200.0);

        // Assert
        assertEquals(TransferResult.TRANSFER_FAILED, result);
        verify(accountService, never()).deposit(anyLong(), anyDouble());
        verifyNoInteractions(notificationService);
    }

    @Test
    @DisplayName("nëse depozita dështon, paratë kthehen te llogaria burimore (kompensim)")
    void shouldRefundSourceWhenDepositFails() {
        // Arrange
        givenAccountsExistAndSourceBalanceIs(500.0);
        doThrow(new RuntimeException("llogaria destinacion nuk përgjigjet"))
                .when(accountService).deposit(DESTINATION, 200.0);

        // Act
        String result = transferService.transfer(SOURCE, DESTINATION, 200.0);

        // Assert
        assertEquals(TransferResult.TRANSFER_FAILED, result);
        InOrder inOrder = inOrder(accountService);
        inOrder.verify(accountService).withdraw(SOURCE, 200.0);
        inOrder.verify(accountService).deposit(DESTINATION, 200.0);
        inOrder.verify(accountService).deposit(SOURCE, 200.0);
        verifyNoInteractions(notificationService);
    }

    @Test
    @DisplayName("nëse njoftimi dështon, transferi mbetet i suksesshëm")
    void shouldStaySuccessfulWhenNotificationFails() {
        // Arrange
        givenAccountsExistAndSourceBalanceIs(500.0);
        doThrow(new RuntimeException("shërbimi i njoftimeve nuk përgjigjet"))
                .when(notificationService).sendNotification(eq(SOURCE), anyString());

        // Act
        String result = transferService.transfer(SOURCE, DESTINATION, 200.0);

        // Assert
        assertEquals(TransferResult.SUCCESS, result);
        verify(accountService).deposit(DESTINATION, 200.0);
        verify(notificationService).sendNotification(eq(DESTINATION), anyString());
    }
}
