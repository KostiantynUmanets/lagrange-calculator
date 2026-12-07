# Lagrange Calculator

A desktop application for Lagrange polynomial interpolation, written in Java (Swing). Developed as a bachelor's thesis at FEI TUKE. The user interface is in Slovak.

## Screenshots

## Features
- Step-by-step solution
- Exact coefficients as fractions (BigInteger)
- Barycentric interpolation
- Interactive graph with zoom and pan
- Light and dark theme

## Running on Windows
1. Download `LagrangeKalkulator-windows.zip` from [Releases](https://github.com/KostiantynUmanets/lagrange-calculator/releases).
2. Extract it.
3. Run `LagrangeKalkulator.exe`. Java is not required.

## Building from source
Requires JDK 21 and Maven.

```
mvn clean package
java -jar target/bakalarka-1.0-SNAPSHOT.jar
```

## Screenshots

### Input points and graph
<img width="1374" height="886" alt="Screenshot_2" src="https://github.com/user-attachments/assets/ef638518-006b-472e-a599-772e1e985d6e" />

### Step-by-step solution
<img width="1474" height="988" alt="Screenshot_5" src="https://github.com/user-attachments/assets/977e3178-5995-4907-b557-79975d1883c1" />

### Alternative theme
<img width="1379" height="880" alt="Screenshot_4" src="https://github.com/user-attachments/assets/99d2083f-8c36-49d1-ac9e-11824d64fdbd" />
