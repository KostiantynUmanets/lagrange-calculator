package org.example;

import java.awt.geom.Point2D;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

public class LagrangeCalculations {

    public enum NodeDistribution {
    }

    public record Rat(BigInteger n, BigInteger d) {
        public Rat(BigInteger n, BigInteger d) {
            if (d.signum() == 0) throw new ArithmeticException("Zero denominator");
            if (d.signum() < 0) {
                n = n.negate();
                d = d.negate();
            }
            BigInteger g = n.gcd(d);
            this.n = n.divide(g);
            this.d = d.divide(g);
        }

        public Rat(long n, long d) {
            this(BigInteger.valueOf(n), BigInteger.valueOf(d));
        }

        public static Rat of(double v) {
            BigDecimal bd = BigDecimal.valueOf(v);
            int scale = bd.scale();
            BigInteger num = bd.unscaledValue();
            if (scale >= 0) {
                return new Rat(num, BigInteger.TEN.pow(scale));
            } else {
                return new Rat(num.multiply(BigInteger.TEN.pow(-scale)), BigInteger.ONE);
            }
        }

        public static final Rat ZERO = new Rat(0L, 1L);
        public static final Rat ONE = new Rat(1L, 1L);

        public Rat add(Rat o) {
            return new Rat(n.multiply(o.d).add(o.n.multiply(d)), d.multiply(o.d));
        }

        public Rat sub(Rat o) {
            return new Rat(n.multiply(o.d).subtract(o.n.multiply(d)), d.multiply(o.d));
        }

        public Rat mul(Rat o) {
            return new Rat(n.multiply(o.n), d.multiply(o.d));
        }

        public Rat div(Rat o) {
            return new Rat(n.multiply(o.d), d.multiply(o.n));
        }

        public Rat negate() {
            return new Rat(n.negate(), d);
        }

        public boolean isZero() {
            return n.signum() == 0;
        }

        public boolean isNeg() {
            return n.signum() < 0;
        }

        public double toDouble() {
            return n.doubleValue() / d.doubleValue();
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Rat(BigInteger n1, BigInteger d1))) return false;
            return n.equals(n1) && d.equals(d1);
        }

    }

    private static Rat[] polyMulLinear(Rat[] p, Rat c) {
        Rat[] r = new Rat[p.length + 1];
        for (int i = 0; i < r.length; i++) r[i] = Rat.ZERO;
        for (int i = 0; i < p.length; i++) {
            r[i + 1] = r[i + 1].add(p[i]);
            r[i]     = r[i].add(p[i].mul(c));
        }
        return r;
    }

    public static Rat[] exactLagrangeCoeffs(List<Point2D.Double> points) {
        int n = points.size();
        Rat[] xs = new Rat[n];
        Rat[] ys = new Rat[n];
        for (int i = 0; i < n; i++) {
            xs[i] = Rat.of(points.get(i).x);
            ys[i] = Rat.of(points.get(i).y);
        }

        Rat[] result = new Rat[n];
        for (int k = 0; k < n; k++) result[k] = Rat.ZERO;

        for (int j = 0; j < n; j++) {
            Rat den = Rat.ONE;
            for (int i = 0; i < n; i++) {
                if (i != j) den = den.mul(xs[j].sub(xs[i]));
            }
            if (den.isZero()) {
                throw new IllegalArgumentException("Duplicitné x súradnice! Všetky x musia byť rôzne.");
            }

            Rat[] poly = new Rat[]{Rat.ONE};
            for (int i = 0; i < n; i++) {
                if (i != j) poly = polyMulLinear(poly, xs[i].negate());
            }

            Rat scale = ys[j].div(den);
            for (int k = 0; k < poly.length; k++) {
                result[k] = result[k].add(scale.mul(poly[k]));
            }
        }
        return result;
    }

    public static double[] computeBarycentricWeights(List<Point2D.Double> points) {
        int n = points.size();
        double[] w = new double[n];
        for (int j = 0; j < n; j++) {
            double wj = 1.0;
            for (int k = 0; k < n; k++) {
                if (k != j) wj *= (points.get(j).x - points.get(k).x);
            }
            w[j] = 1.0 / wj;
        }
        return w;
    }

    public static double evaluateBarycentricLagrange(double x, List<Point2D.Double> points, double[] weights) {
        int n = points.size();
        for (Point2D.Double point : points) if (Math.abs(x - point.x) < 1e-15) return point.y;
        double num = 0, den = 0;
        for (int j = 0; j < n; j++) {
            double t = weights[j] / (x - points.get(j).x);
            num += t * points.get(j).y;
            den += t;
        }
        return num / den;
    }

    public record VerticalFraction(String numerator, String denominator, boolean isNegative) {
    }

    public static List<VerticalFraction> generateVerticalFractions(List<Point2D.Double> points) {
        int n = points.size();
        Rat[] xs = new Rat[n];
        Rat[] ys = new Rat[n];
        for (int i = 0; i < n; i++) {
            xs[i] = Rat.of(points.get(i).x);
            ys[i] = Rat.of(points.get(i).y);
        }

        List<VerticalFraction> result = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            Rat den = Rat.ONE;
            for (int j = 0; j < n; j++) {
                if (j != i) den = den.mul(xs[i].sub(xs[j]));
            }

            Rat[] numPoly = new Rat[]{ys[i]};
            for (int j = 0; j < n; j++) {
                if (j != i) numPoly = polyMulLinear(numPoly, xs[j].negate());
            }

            boolean neg = den.isNeg();
            Rat absDen = neg ? den.negate() : den;

            result.add(new VerticalFraction(polyRatToString(numPoly), ratDisplayStr(absDen), neg));
        }
        return result;
    }

    private static String polyRatToString(Rat[] poly) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (int k = poly.length - 1; k >= 0; k--) {
            Rat c = poly[k];
            if (c.isZero()) continue;
            boolean neg = c.isNeg();
            Rat abs = neg ? c.negate() : c;

            if (!first) sb.append(neg ? " − " : " + ");
            else if (neg) sb.append("−");

            boolean isOne = abs.equals(Rat.ONE);
            if (k == 0 || !isOne) sb.append(ratDisplayStr(abs));
            if (k == 1) sb.append("x");
            else if (k > 1) sb.append("x").append(toSuperscript(k));

            first = false;
        }
        return sb.isEmpty() ? "0" : sb.toString();
    }

    private static String ratDisplayStr(Rat r) {
        Rat abs = r.isNeg() ? r.negate() : r;
        if (abs.d.equals(BigInteger.ONE)) return abs.n.toString();
        return abs.n + "/" + abs.d;
    }

    public static String toSubscript(int n) { return toSubscript(String.valueOf(n)); }

    public static String toSubscript(String text) {
        String[] sub = {"₀", "₁", "₂", "₃", "₄", "₅", "₆", "₇", "₈", "₉"};
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray())
            sb.append(Character.isDigit(c) ? sub[c - '0'] : String.valueOf(c));
        return sb.toString();
    }

    public static String toSuperscript(int n) {
        String[] sup = {"⁰", "¹", "²", "³", "⁴", "⁵", "⁶", "⁷", "⁸", "⁹"};
        StringBuilder sb = new StringBuilder();
        for (char c : String.valueOf(n).toCharArray())
            sb.append(Character.isDigit(c) ? sup[c - '0'] : String.valueOf(c));
        return sb.toString();
    }
}