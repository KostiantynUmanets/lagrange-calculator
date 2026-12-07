package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Point2D;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class BigFractionPanel extends JPanel {

    private static class Term {
        BigInteger num, den;
        int power;
        boolean isNeg;
    }

    private final List<Term> terms = new ArrayList<>();
    private int cachedRows = 1;
    private int maxLineWidth = Integer.MAX_VALUE;

    private static final Logger LOG = Logger.getLogger(BigFractionPanel.class.getName());
    private static final String[] SUPERSCRIPTS = {"⁰","¹","²","³","⁴","⁵","⁶","⁷","⁸","⁹"};

    public void setMaxLineWidth(int w) { this.maxLineWidth = w; }

    public BigFractionPanel() {
        setOpaque(true);
        setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
    }

    public void setPolynomial(List<Point2D.Double> points) {
        terms.clear();
        if (points == null || points.isEmpty()) { repaint(); return; }
        try {
            LagrangeCalculations.Rat[] cs = LagrangeCalculations.exactLagrangeCoeffs(points);
            for (int i = cs.length - 1; i >= 0; i--) {
                LagrangeCalculations.Rat c = cs[i];
                if (c.isZero()) continue;
                Term t = new Term();
                t.isNeg = c.isNeg();
                t.num   = c.n().abs();
                t.den   = c.d();
                t.power = i;
                terms.add(t);
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Ошибка вычисления полинома Лагранжа", e);
        }
        revalidate();
        repaint();
    }

    private int termWidth(FontMetrics fm, Term t, boolean isFirst) {
        boolean hasDen = !t.den.equals(BigInteger.ONE);
        int w = 0;
        if (isFirst) { if (t.isNeg) w += fm.stringWidth("− "); }
        else         { w += fm.stringWidth(t.isNeg ? " − " : " + "); }
        if (hasDen) w += Math.max(fm.stringWidth(t.num.toString()), fm.stringWidth(t.den.toString())) + 8;
        else        w += fm.stringWidth(t.num.toString());
        if (t.power > 0) w += fm.stringWidth(t.power == 1 ? "·x" : "·x" + sup(t.power)) + 2;
        return w + 8;
    }

    private List<List<Integer>> buildLines(FontMetrics fm, int avail) {
        Font lblFont = new Font("Monospaced", Font.BOLD, ThemeManager.getBaseFontSize() + 4);
        int lblW = getFontMetrics(lblFont).stringWidth("L(x) = ") + 4;

        List<List<Integer>> lines = new ArrayList<>();
        List<Integer> cur = new ArrayList<>();
        int curW = 0;

        for (int i = 0; i < terms.size(); i++) {
            boolean isVeryFirst = lines.isEmpty() && cur.isEmpty();
            int tw = termWidth(fm, terms.get(i), isVeryFirst);
            int limit = lines.isEmpty() ? Math.max(avail - lblW, 80) : avail;
            if (curW + tw > limit && !cur.isEmpty()) {
                lines.add(cur);
                cur = new ArrayList<>();
                curW = 0;
                tw = termWidth(fm, terms.get(i), true);
            }
            cur.add(i);
            curW += tw;
        }
        if (!cur.isEmpty()) lines.add(cur);
        return lines;
    }

    @Override
    protected void paintComponent(Graphics g) {
        setBackground(ThemeManager.getSecondaryBackground());
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (terms.isEmpty()) {
            g2.setFont(ThemeManager.getBoldFont());
            g2.setColor(ThemeManager.getTextColor());
            g2.drawString("Zadajte údaje a stlačte VYPOČÍTAŤ", 15, 40);
            return;
        }

        Font fnt     = frF();
        Font lblFont = new Font("Monospaced", Font.BOLD, ThemeManager.getBaseFontSize() + 4);
        g2.setFont(fnt);
        FontMetrics fm  = g2.getFontMetrics(fnt);
        FontMetrics fmL = g2.getFontMetrics(lblFont);
        int lH  = fm.getHeight();
        int fH  = lH * 2 + 10;
        int lY  = lH + 4;
        int lblW = fmL.stringWidth("L(x) = ") + 4;

        int avail = maxLineWidth < Integer.MAX_VALUE
                ? maxLineWidth
                : Math.max(getWidth() - 30, 200);
        List<List<Integer>> lines = buildLines(fm, avail);

        int rowH   = fH + 14;
        int startY = 12;

        if (lines.size() != cachedRows) {
            cachedRows = lines.size();
            SwingUtilities.invokeLater(() -> { revalidate(); repaint(); });
        }

        for (int li = 0; li < lines.size(); li++) {
            int yTop   = startY + li * rowH;
            int eqBase = yTop + lY + 1;

            if (li == 0) {
                g2.setFont(lblFont);
                g2.setColor(ThemeManager.getTextColor());
                g2.drawString("L(x) = ", 10, eqBase);
            }
            int x = lblW + 10;

            List<Integer> row = lines.get(li);
            for (int ki = 0; ki < row.size(); ki++) {
                int  ti = row.get(ki);
                Term t  = terms.get(ti);
                boolean hasDen  = !t.den.equals(BigInteger.ONE);
                boolean isFirst = (li == 0 && ki == 0);

                g2.setFont(fnt);
                fm = g2.getFontMetrics();
                g2.setColor(ThemeManager.getTextColor());

                if (isFirst) {
                    if (t.isNeg) { g2.drawString("− ", x, eqBase); x += fm.stringWidth("− "); }
                } else {
                    String sign = t.isNeg ? " − " : " + ";
                    g2.drawString(sign, x, eqBase);
                    x += fm.stringWidth(sign);
                }

                String ns = t.num.toString(), ds = t.den.toString();
                if (hasDen) {
                    int nw = fm.stringWidth(ns), dw = fm.stringWidth(ds);
                    int mw = Math.max(nw, dw) + 8;
                    g2.setColor(ThemeManager.getAccentColor());
                    g2.drawString(ns, x + (mw - nw) / 2, yTop + lY - 3);
                    g2.setColor(ThemeManager.getTextColor());
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawLine(x, yTop + lY, x + mw, yTop + lY);
                    g2.setColor(ThemeManager.getAccentColor());
                    g2.drawString(ds, x + (mw - dw) / 2, yTop + lY + lH + 2);
                    x += mw;
                } else {
                    g2.setColor(ThemeManager.getAccentColor());
                    g2.drawString(ns, x, eqBase);
                    x += fm.stringWidth(ns);
                }

                if (t.power > 0) {
                    String xp = t.power == 1 ? "·x" : "·x" + sup(t.power);
                    g2.setFont(fnt);
                    fm = g2.getFontMetrics();
                    g2.setColor(ThemeManager.getAccentColor());
                    g2.drawString(xp, x, eqBase);
                    x += fm.stringWidth(xp) + 2;
                }
                x += 6;
            }
        }
    }

    @Override
    public Dimension getPreferredSize() {
        if (terms.isEmpty()) return new Dimension(600, 80);
        Font fnt = frF();
        FontMetrics fm = getFontMetrics(fnt);
        int lH   = fm.getHeight();
        int fH   = lH * 2 + 10;
        int rowH = fH + 14;
        int h    = 12 + cachedRows * rowH + 20;
        Font lblFont = new Font("Monospaced", Font.BOLD, ThemeManager.getBaseFontSize() + 4);
        int total = getFontMetrics(lblFont).stringWidth("L(x) = ") + 4;
        for (int i = 0; i < terms.size(); i++) total += termWidth(fm, terms.get(i), i == 0);
        int w = maxLineWidth < Integer.MAX_VALUE ? maxLineWidth : Math.min(total + 40, 8000);
        return new Dimension(Math.max(400, w), h);
    }

    private Font frF() { return ThemeManager.getFracFont(); }

    private String sup(int n) {
        StringBuilder b = new StringBuilder();
        for (char c : String.valueOf(n).toCharArray())
            if (Character.isDigit(c)) b.append(SUPERSCRIPTS[c - '0']);
        return b.toString();
    }
}