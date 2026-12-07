# Lagrangeov kalkulátor

Desktopová aplikácia v Jave (Swing) na Lagrangeovu interpoláciu. Bakalárska práca, FEI TUKE.

## Funkcie
- postup výpočtu krok za krokom
- presné koeficienty v zlomkoch (BigInteger)
- barycentrická interpolácia
- interaktívny graf s približovaním a posúvaním
- svetlá a tmavá téma

## Spustenie (Windows)
1. Stiahnite `LagrangeKalkulator-windows.zip` zo sekcie Releases.
2. Rozbaľte ho.
3. Spustite `LagrangeKalkulator.exe`. Java nie je potrebná.

## Zostavenie zo zdroja
Vyžaduje JDK 21 a Maven.

```
mvn clean package
java -jar target/bakalarka-1.0-SNAPSHOT.jar
```