# Banking Transfer System — TDD (Java 5)

**Dega:** `albantahiri` · **Studenti:** Alban Tahiri · **Tema:** TDD for Microservices and Distributed Systems

`TransferService.transfer(from, to, amount)` transferon para mes dy llogarive. `AccountService` dhe `NotificationService` janë shërbime të jashtme, si në mikroservise; në teste zëvendësohen me Mockito.

## Rregullat dhe testet

| # | Rregulli | Rezultati kur shkelet | Testi |
|---|---|---|---|
| 1 | Shuma > 0 (edhe `NaN` dhe `Infinity` refuzohen) | `INVALID_AMOUNT` | `shouldRejectInvalidAmount` (5 vlera), kufiri `0.01` |
| 2 | Llogaria burimore ekziston | `SOURCE_ACCOUNT_NOT_FOUND` | `shouldRejectWhenSourceAccountDoesNotExist` |
| 3 | Llogaria destinacion ekziston | `DESTINATION_ACCOUNT_NOT_FOUND` | `shouldRejectWhenDestinationAccountDoesNotExist` |
| 4 | Bilanci mjafton | `INSUFFICIENT_FUNDS` | `199.99 < 200` refuzohet; `200 = 200` pranohet |
| 5 | Paratë tërhiqen nga burimi | — | `shouldWithdrawFromSourceBeforeDepositingToDestination` |
| 6 | Paratë depozitohen te destinacioni | — | i njëjti test, me `InOrder` |
| 7 | Pas suksesit dërgohet njoftimi | — | të dyja llogaritë njoftohen, vetëm pas depozitës |
| + | Nuk lejohet transfer te vetja | `SAME_ACCOUNT` | `shouldRejectTransferToSameAccount` |

Çdo transfer i refuzuar kontrollon edhe që asnjë para nuk lëvizi dhe asnjë njoftim nuk u dërgua (`assertNothingWasMoved`).

## Sistemet e shpërndara: kur një shërbim dështon

| Dështimi | Sjellja | Pse |
|---|---|---|
| `withdraw` dështon | `TRANSFER_FAILED`, pa depozitë, pa njoftim | asgjë nuk ka lëvizur |
| `deposit` dështon | paratë **kthehen te burimi**, `TRANSFER_FAILED` | kompensim (modeli Saga): paratë nuk humbin |
| njoftimi dështon | transferi mbetet `SUCCESS`, llogaria tjetër njoftohet | paratë kanë lëvizur; njoftimi nuk e kthen transferin |

Kufizim: nëse dështon edhe kthimi i parave (kompensimi), gabimi i kalon thirrësit. Në një sistem real, ky rast do të ruhej për t'u riprovuar më vonë.

## Testet: Arrange – Act – Assert

Çdo test ka tri pjesë:
- **Arrange:** përgatit mock-et me `when(...)`.
- **Act:** thërret `transfer(...)`.
- **Assert:** kontrollon rezultatin dhe thirrjet me `verify`, `InOrder` dhe `verifyNoInteractions`.

~~~java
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
~~~

## Ciklet RED → GREEN → REFACTOR

| Commit | Faza | Çfarë u bë | `mvn test` |
|---|---|---|---|
| 1 | CHORE | struktura standarde Maven (`src/main/java/com/banking`, `src/test/java/com/banking`). Në `main` testi nuk gjendej dhe ekzekutoheshin 0 teste | 1 test, 1 dështim (`null`) |
| 2 | RED | cikli 1: rregullat 5–6, radha tërheqje → depozitë | 2 teste, 2 dështime |
| 3 | GREEN | tërheqja dhe depozita, `SUCCESS` | 2/2 |
| 4 | RED | cikli 2: rregullat 1–4 dhe llogaria e njëjtë | 13 teste, 9 dështime (2 testet e kufirit kalonin që në ciklin 1) |
| 5 | GREEN | validimet me kodet e refuzimit | 13/13 |
| 6 | RED | cikli 3: rregulli 7, njoftimet | 15 teste, 2 dështime |
| 7 | GREEN | njoftimi i të dyja llogarive pas depozitës | 15/15 |
| 8 | REFACTOR | `TransferResult` për kodet, `validate()`, `notifyAccounts()` | 15/15 |
| 9 | RED | cikli 4: dështimet e shërbimeve | nuk kompilohet (`TRANSFER_FAILED` mungon) |
| 10 | GREEN | `try/catch`, kompensimi dhe njoftimi "best effort" | **18/18** |

Testi i profesoreshës, `shouldTransferMoneySuccessfully`, mbeti i pandryshuar dhe kalon.

## Ekzekutimi

~~~bash
mvn test
~~~

Kërkesat: JDK 21+ dhe Maven.
