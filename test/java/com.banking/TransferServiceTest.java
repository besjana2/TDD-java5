package com.banking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransferServiceTest {

    private AccountService accountService;
    private NotificationService notificationService;
    private TransferService transferService;

    @BeforeEach
    void setUp() {
        accountService = mock(AccountService.class);
        notificationService = mock(NotificationService.class);

        transferService = new TransferService(
                accountService, notificationService);
    }

    @ParameterizedTest
    @ValueSource(doubles = {
            0.0,
            -10.0,
            Double.NaN,
            Double.POSITIVE_INFINITY,
            Double.NEGATIVE_INFINITY
    })
    void refuzonShumenEPavlefshme(double amount) {
        assertThrows(
                IllegalArgumentException.class,
                () -> transferService.transfer(1L, 2L, amount));

        verifyNoInteractions(accountService, notificationService);
    }

    @Test
    void refuzonKurLlogariaBurimoreNukEkziston() {
        when(accountService.accountExists(1L)).thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> transferService.transfer(1L, 2L, 100.0));

        verify(accountService).accountExists(1L);
        verifyNoMoreInteractions(accountService);
        verifyNoInteractions(notificationService);
    }

    @Test
    void refuzonKurLlogariaDestinacionNukEkziston() {
        when(accountService.accountExists(1L)).thenReturn(true);
        when(accountService.accountExists(2L)).thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> transferService.transfer(1L, 2L, 100.0));

        verify(accountService).accountExists(1L);
        verify(accountService).accountExists(2L);
        verifyNoMoreInteractions(accountService);
        verifyNoInteractions(notificationService);
    }

    @Test
    void refuzonKurBilanciEshteIPamjaftueshem() {
        when(accountService.accountExists(1L)).thenReturn(true);
        when(accountService.accountExists(2L)).thenReturn(true);
        when(accountService.getBalance(1L)).thenReturn(50.0);

        assertThrows(
                IllegalStateException.class,
                () -> transferService.transfer(1L, 2L, 100.0));

        verify(accountService).accountExists(1L);
        verify(accountService).accountExists(2L);
        verify(accountService).getBalance(1L);
        verifyNoMoreInteractions(accountService);
        verifyNoInteractions(notificationService);
    }

    @ParameterizedTest
    @ValueSource(doubles = {100.0, 500.0})
    void transferonDheNjoftonNeRendinEDuhur(double balance) {
        when(accountService.accountExists(1L)).thenReturn(true);
        when(accountService.accountExists(2L)).thenReturn(true);
        when(accountService.getBalance(1L)).thenReturn(balance);

        String result = transferService.transfer(1L, 2L, 100.0);

        assertEquals("Transferimi u krye me sukses.", result);

        InOrder order = inOrder(accountService, notificationService);

        order.verify(accountService).accountExists(1L);
        order.verify(accountService).accountExists(2L);
        order.verify(accountService).getBalance(1L);
        order.verify(accountService).withdraw(1L, 100.0);
        order.verify(accountService).deposit(2L, 100.0);
        order.verify(notificationService).sendNotification(
                1L,
                "Transferimi i 100.0 ne llogarine 2 u krye me sukses.");

        verifyNoMoreInteractions(accountService, notificationService);
    }

    @Test
    void nukDepozitonDheNukNjoftonKurTerheqjaDeshton() {
        when(accountService.accountExists(1L)).thenReturn(true);
        when(accountService.accountExists(2L)).thenReturn(true);
        when(accountService.getBalance(1L)).thenReturn(500.0);

        RuntimeException failure =
                new RuntimeException("Terheqja deshtoi");

        doThrow(failure)
                .when(accountService).withdraw(1L, 100.0);

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> transferService.transfer(1L, 2L, 100.0));

        assertSame(failure, thrown);
        verify(accountService, never()).deposit(anyLong(), anyDouble());
        verifyNoInteractions(notificationService);
    }

    @Test
    void nukNjoftonKurDepozitimiDeshton() {
        when(accountService.accountExists(1L)).thenReturn(true);
        when(accountService.accountExists(2L)).thenReturn(true);
        when(accountService.getBalance(1L)).thenReturn(500.0);

        RuntimeException failure =
                new RuntimeException("Depozitimi deshtoi");

        doThrow(failure)
                .when(accountService).deposit(2L, 100.0);

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> transferService.transfer(1L, 2L, 100.0));

        assertSame(failure, thrown);
        verifyNoInteractions(notificationService);
    }
}