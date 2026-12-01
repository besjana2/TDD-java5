# BankingTransferSystem: TDD me JUnit 5 dhe Mockito

[![CI](https://github.com/ermiradakaubt/TDD-java5/actions/workflows/ci.yml/badge.svg?branch=seladinbegu)](https://github.com/ermiradakaubt/TDD-java5/actions/workflows/ci.yml)

Ushtrim për sistemin e transferimit bankar: klasa `TransferService.transfer(from, to, amount)` u implementua me **TDD**, çdo rregull në një cikël Red → Green → Refactor, me një commit për çdo fazë. Shërbimet `AccountService` dhe `NotificationService` janë interfejse që në teste zëvendësohen me **mock-e Mockito**.

## Rregullat dhe testet

| # | Rregulli | Rezultati kur dështon | Testi |
|---|----------|-----------------------|-------|
| 1 | Shuma duhet të jetë më e madhe se zero | `INVALID_AMOUNT` | `TransferServiceAmountTest` (0, -1, -200) |
| 2 | Llogaria burimore duhet të ekzistojë | `SOURCE_ACCOUNT_NOT_FOUND` | `TransferServiceAccountTest` |
| 3 | Llogaria destinacion duhet të ekzistojë | `DESTINATION_ACCOUNT_NOT_FOUND` | `TransferServiceAccountTest` |
| 4 | Duhet të ketë bilanc të mjaftueshëm | `INSUFFICIENT_BALANCE` | `TransferServiceBalanceTest` (përfshirë rastin kufitar: bilanci = shuma) |
| 5 | Paratë tërhiqen nga llogaria burimore | | `TransferServiceTest` (e profesoreshës) |
| 6 | Paratë depozitohen në llogarinë destinacion | | `TransferServiceTest` (e profesoreshës) |
| 7 | Pas transferimit të suksesshëm dërgohet njoftimi | `SUCCESS` | `TransferServiceNotificationTest` (njoftimi pas `deposit`, me `InOrder`) |

Gjithsej 9 ekzekutime testesh. Kur asnjë rregull nuk shkelet, `transfer` kthen `SUCCESS`. Në rastet e gabimit nuk bëhet `withdraw`, `deposit` dhe nuk dërgohet njoftim.

Mesazhet e gabimeve (`INVALID_AMOUNT` etj.) janë zgjedhur në të njëjtin stil me `SUCCESS` nga testi i profesoreshës. Njoftimi dërgohet te llogaria burimore.

## Procesi TDD (historiku i commit-eve)

| Cikli | RED | GREEN | REFACTOR |
|-------|-----|-------|----------|
| Sukses (testi i profesoreshës) | testi ekzistues | `GREEN: implement successful transfer` | konstanta `SUCCESS` dhe `canTransfer` |
| 1. Shuma | test për shumën | `reject transfer when amount is not greater than zero` | |
| 2. Burimi | test për burimin | `reject transfer when source account does not exist` | |
| 3. Destinacioni | test për destinacionin | `reject transfer when destination account does not exist` | `hasSufficientBalance` (pa kontrollin e dyfishtë) |
| 4. Bilanci | teste për bilancin | `reject transfer when balance is insufficient` | |
| 7. Njoftimi | test për njoftimin | `send notification after successful transfer` | |

Testet e reja janë shtuar në skedarë të veçantë që të mos preket testi i profesoreshës.

## Struktura

```
src/main/java/com.banking/   AccountService, NotificationService, TransferService
test/java/com.banking/       testet (pom.xml: testSourceDirectory = test/java)
.github/workflows/ci.yml     CI pipeline (GitHub Actions)
```

Testet ndodhen te `test/java/` dhe jo te `src/test/java/`, prandaj `pom.xml` ka `<testSourceDirectory>test/java</testSourceDirectory>` që Maven t'i gjejë.

## Si ekzekutohen testet

```
mvn test
```

## CI pipeline

Skedari `.github/workflows/ci.yml` niset automatikisht në çdo `push` dhe `pull_request` (JDK 21 Temurin):

1. `actions/checkout`: merr kodin
2. `actions/setup-java`: instalon JDK 21 me cache të Maven
3. `mvn -B -DskipTests clean package`: build
4. `mvn -B test`: ekzekuton testet
5. Përmbledhja e rezultateve te `GITHUB_STEP_SUMMARY` dhe ngarkimi i raporteve të testeve (`if: always()`, edhe kur testet dështojnë)

Teknologjitë: Java 21, Maven, JUnit 5, Mockito (`mockito-junit-jupiter`, strict stubs), GitHub Actions.
