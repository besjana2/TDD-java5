# Sistemi i transferimit bankar

## Kerkesat e transferimit

1. Shuma e transferimit duhet te jete me e madhe se zero.
2. Llogaria burimore duhet te ekzistoje.
3. Llogaria destinacion duhet te ekzistoje.
4. Llogaria burimore duhet te kete bilanc te mjaftueshem.
5. Shuma duhet te terhiqet nga llogaria burimore.
6. Shuma duhet te depozitohet ne llogarine destinacion.
7. Pas transferimit te suksesshem duhet te dergohet njoftim.

## Procesi TDD

Testet u ekzekutuan me komanden:

```shell
mvn test
```

### RED

Testet u shtuan para implementimit te logjikes se transferimit. Deshtimi ishte i pritshem ne kete faze.

```text
[ERROR] Tests run: 5, Failures: 5, Errors: 0, Skipped: 0
[ERROR] expected: <SUCCESS> but was: <null>
[ERROR] BUILD FAILURE
```

Deshtuan kontrollet per shumen, llogarine burimore, llogarine destinacion, bilancin e mjaftueshem dhe transferimin e suksesshem.

### GREEN

U implementuan validimet, terheqja dhe depozitimi i shumes, si dhe njoftimi pas suksesit. Te gjitha testet kaluan.

```text
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

### REFACTOR

Validimet u nxoren ne metoda private dhe testet u pastruan duke perdorur konstante per ID-te e llogarive dhe shumen. Sjellja nuk ndryshoi dhe te gjitha testet vazhduan te kalojne.

```text
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```
