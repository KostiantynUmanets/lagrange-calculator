package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.Point2D;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

public class DetailsPanel extends JPanel {

    private final JLabel title;
    private final JButton backBtn;
    private final JScrollPane scroll;
    private final JPanel contentPanel;

    private List<Point2D.Double> lastPoints;

    private int vpWidth = 860;

    public DetailsPanel(LagrangeCalculator parent) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        title = new JLabel("PODROBNÉ RIEŠENIE \u2014 KROK ZA KROKOM", JLabel.CENTER);
        add(title, BorderLayout.NORTH);

        contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(true);

        scroll = new JScrollPane(contentPanel,
                JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.getVerticalScrollBar().setUnitIncrement(28);
        scroll.getHorizontalScrollBar().setUnitIncrement(20);
        add(scroll, BorderLayout.CENTER);

        scroll.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int w = scroll.getViewport().getWidth();
                if (w > 80 && w != vpWidth) {
                    vpWidth = w;
                    if (lastPoints != null) SwingUtilities.invokeLater(DetailsPanel.this::rebuild);
                }
            }
        });

        backBtn = new JButton("\u2190 SP\u00C4\u0164 NA GRAF");
        backBtn.setFocusPainted(false);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.setPreferredSize(new Dimension(0, 50));
        backBtn.addActionListener(e -> parent.showCalculator());
        add(backBtn, BorderLayout.SOUTH);

        applyTheme();
    }

    private Font hF()  { return new Font("Dialog",     Font.BOLD,  ThemeManager.getBaseFontSize() + 4); }
    private Font sF()  { return new Font("Dialog",     Font.BOLD,  ThemeManager.getBaseFontSize() + 2); }
    private Font tF()  { return new Font("Monospaced", Font.PLAIN, ThemeManager.getBaseFontSize()); }
    private Font frF() { return new Font("Monospaced", Font.PLAIN, ThemeManager.getBaseFontSize() + 2); }
    private Font lbF() { return new Font("Dialog",     Font.BOLD,  ThemeManager.getBaseFontSize() + 1); }

    private int computeFractionWidth(int vp) { return Math.max(vp - 40, 200); }
    private boolean needHorizontalScroll(int totalWidth, int vp) { return totalWidth > vp - 40; }

    public void setDetailsData(List<Point2D.Double> points, LagrangeCalculations.NodeDistribution dist) {
        this.lastPoints = points;
        rebuild();
    }

    private void rebuild() {
        contentPanel.removeAll();
        List<Point2D.Double> pts = lastPoints;
        if (pts == null || pts.isEmpty()) { contentPanel.revalidate(); contentPanel.repaint(); return; }
        int n = pts.size();

        LagrangeCalculations.Rat[] coeffs = LagrangeCalculations.exactLagrangeCoeffs(pts);
        LagrangeCalculations.Rat[] xs = new LagrangeCalculations.Rat[n];
        LagrangeCalculations.Rat[] ys = new LagrangeCalculations.Rat[n];
        for (int i = 0; i < n; i++) {
            xs[i] = LagrangeCalculations.Rat.of(pts.get(i).x);
            ys[i] = LagrangeCalculations.Rat.of(pts.get(i).y);
        }

        H("Lagrangeova interpol\u00E1cia \u2014 \u00FAvod");
        T("Cie\u013E: n\u00E1js\u0165 polyn\u00F3m L(x) stup\u0148a \u2264 " + (n - 1)
                + ", ktor\u00FD prechádza presne cez v\u0161etk\u00FDch " + n + " zadan\u00FDch bodov.");
        sp(6);
        T("Lagrangeov interpola\u010Dn\u00FD vzorec:");
        sp(5);
        addFLabel("   L(x)  =  \u03A3  f(x\u1D62) \u00B7 l\u1D62(x)     pre  i = 0, 1, \u2026, " + (n - 1));
        sp(10);
        T("kde b\u00E1zick\u00FD polyn\u00F3m l\u1D62(x) je definovan\u00FD nasledovným zlomkom:");
        sp(8);
        contentPanel.add(new DefinitionFracPanel());
        sp(16);

        H("1.  Zadan\u00E9 interpola\u010Dn\u00E9 body");
        T("M\u00E1me " + n + (n == 1 ? " bod:" : " bodov:"));
        sp(6);
        for (int i = 0; i < n; i++)
            addIdxLine("   P", i, "  \u2192   x", i,
                    " = " + fd(pts.get(i).x) + "     y", i, " = " + fd(pts.get(i).y));
        sp(16);

        H("2.  V\u00FDpo\u010Det b\u00E1zick\u00FDch polyn\u00F3mov l\u1D62(x)");
        T("Ka\u017Ed\u00FD b\u00E1zick\u00FD polyn\u00F3m l\u1D62(x) sp\u013C\u0148a podmienky:");
        sp(3);
        addFLabel("   l\u1D62(x\u1D62) = 1     a     l\u1D62(x\u2C7C) = 0   pre v\u0161etky j \u2260 i");
        sp(12);

        for (int i = 0; i < n; i++) {
            contentPanel.add(new BasisHeaderPanel(i));
            sp(10);

            addBoldLabel("Menovate\u013E:");
            sp(4);

            LagrangeCalculations.Rat den = LagrangeCalculations.Rat.ONE;
            List<String> denSymTerms = new ArrayList<>();
            List<String> denValTerms = new ArrayList<>();
            for (int j = 0; j < n; j++) {
                if (j == i) continue;
                LagrangeCalculations.Rat diff = xs[i].sub(xs[j]);
                denSymTerms.add("(" + fd(pts.get(i).x) + " \u2212 " + fd(pts.get(j).x) + ")");
                denValTerms.add("(" + rs(diff) + ")");
                den = den.mul(diff);
            }
            addWrappedTermLine("     = ", denSymTerms, " \u00B7 ");
            addWrappedTermLine("     = ", denValTerms, " \u00B7 ", "  =  " + rs(den));
            sp(12);

            addBoldLabel("\u010Citateľ:");
            sp(4);

            List<String> numSymTerms = new ArrayList<>();
            for (int j = 0; j < n; j++) {
                if (j == i) continue;
                numSymTerms.add("(x \u2212 " + fd(pts.get(j).x) + ")");
            }
            addWrappedTermLine("     = ", numSymTerms, " \u00B7 ");

            LagrangeCalculations.Rat[] np = {LagrangeCalculations.Rat.ONE};
            for (int j = 0; j < n; j++)
                if (j != i) np = pmul(np, xs[j].negate());
            addWrappedPolyLine("     = ", ps(np));
            sp(12);

            addBoldLabel("l\u1D62(x)  =");
            sp(4);
            boolean neg = den.isNeg();
            String numStr = ps(np);
            String denStr = rs(neg ? den.negate() : den);
            contentPanel.add(new BasisResultPanel(i, numStr, denStr, neg));
            sp(22);
        }
        sp(6);

        H("3.  Zostavenie  L(x)  =  \u03A3  f(x\u1D62) \u00B7 l\u1D62(x)");
        T("Dosad\u00EDme hodnoty f(x\u1D62) ku ka\u017Ed\u00E9mu b\u00E1zick\u00E9mu polyn\u00F3mu:");
        sp(6);
        for (int i = 0; i < n; i++)
            addIdxLine("     y", i, " = " + fd(pts.get(i).y), -1, "", -1, "");
        sp(12);
        contentPanel.add(new AlignedFractionsPanel(LagrangeCalculations.generateVerticalFractions(pts)));
        sp(20);

        H("4.  Zjednodu\u0161en\u00FD tvar  L(x)");
        T("Po roznásob\u00E9n\u00ED z\u00E1vorok a zl\u00FA\u010Den\u00ED podobn\u00FDch \u010Dlenov dost\u00E1vame:");
        sp(10);
        BigFractionPanel bigFP = new BigFractionPanel();
        bigFP.setMaxLineWidth(computeFractionWidth(vpWidth));
        bigFP.setPolynomial(pts);
        bigFP.setAlignmentX(Component.LEFT_ALIGNMENT);
        bigFP.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        contentPanel.add(bigFP);
        sp(20);

        H("5.  Overenie  \u2014  L(x\u1D62) = f(x\u1D62) ?");
        T("Dosad\u00EDme sp\u00E4\u0165 ka\u017Ed\u00FD uzlov\u00FD bod do polyn\u00F3mu a overíme:");
        sp(6);
        boolean allOk = true;
        for (int i = 0; i < n; i++) {
            LagrangeCalculations.Rat v = LagrangeCalculations.Rat.ZERO;
            LagrangeCalculations.Rat xp = LagrangeCalculations.Rat.ONE;
            for (LagrangeCalculations.Rat coeff : coeffs) { v = v.add(coeff.mul(xp)); xp = xp.mul(xs[i]); }
            boolean eq = v.equals(ys[i]);
            allOk = allOk && eq;
            String res = rs(v);
            if (res.length() > 30) res = String.format("%.6f", v.toDouble());
            M("   L(" + fd(pts.get(i).x) + ")  =  " + res
                    + "   " + (eq ? "\u2713  = y" + sub(i) : "\u2248  y" + sub(i)));
        }
        sp(8);
        T(allOk ? "\u2713  Polyn\u00F3m prechádza presne v\u0161etk\u00FDmi zadán\u00FDmi bodmi."
                : "\u26A0  Niektoré hodnoty sú aproximácie (zaokrúhlenie).");
        sp(30);

        contentPanel.revalidate();
        contentPanel.repaint();
        SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(0));
    }

    private void H(String s) {
        sp(6);
        JLabel l = new JLabel("  " + s);
        l.setFont(hF());
        l.setForeground(ThemeManager.getAccentColor());
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(l);
        sp(6);
    }

    private void T(String s) { lbl(s, tF(), ThemeManager.getTextColor()); }
    private void M(String s) { lbl(s, frF(), ThemeManager.getTextColor()); }

    private void lbl(String s, Font f, Color c) {
        JLabel l = new JLabel(s);
        l.setFont(f);
        l.setForeground(c);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(l);
    }

    private void addBoldLabel(String s) {
        JLabel l = new JLabel(s, JLabel.CENTER);
        l.setFont(lbF());
        l.setForeground(ThemeManager.getAccentColor());
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, l.getPreferredSize().height + 2));
        contentPanel.add(l);
    }

    private void addFLabel(String s) {
        JLabel l = new JLabel(s);
        l.setFont(new Font("Dialog", Font.PLAIN, ThemeManager.getBaseFontSize() + 1));
        l.setForeground(ThemeManager.getTextColor());
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(l);
    }

    private void sp(int h) { contentPanel.add(Box.createRigidArea(new Dimension(0, h))); }

    private void addIdxLine(String pre1, int i1, String m1, int i2, String m2, int i3, String suf) {
        IdxLinePanel p = new IdxLinePanel(pre1, i1, m1, i2, m2, i3, suf);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(p);
    }

    private void addWrappedTermLine(String prefix, List<String> terms, String sep) {
        addWrappedTermLine(prefix, terms, sep, "");
    }

    private void addWrappedTermLine(String prefix, List<String> terms, String sep, String suffix) {
        Font f = frF();
        FontMetrics fm = getFontMetrics(f);
        int prefW  = fm.stringWidth(prefix);
        int contW  = fm.stringWidth("            ");
        int avail  = Math.max(vpWidth - prefW - 10, 100);
        int availC = Math.max(vpWidth - contW - 10, 100);

        List<String> lines = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        int curW = 0;
        for (int i = 0; i < terms.size(); i++) {
            String term = terms.get(i);
            String termWithSep = (i < terms.size() - 1) ? term + sep : term;
            int tw  = fm.stringWidth(termWithSep);
            int lim = lines.isEmpty() ? avail : availC;
            if (curW + tw > lim && curW > 0) {
                lines.add(cur.toString()); cur = new StringBuilder(); curW = 0;
            }
            cur.append(termWithSep); curW += tw;
        }
        if (!suffix.isEmpty()) {
            int sw  = fm.stringWidth(suffix);
            int lim = lines.isEmpty() ? avail : availC;
            if (curW + sw > lim && curW > 0) { lines.add(cur.toString()); cur = new StringBuilder(); }
            cur.append(suffix);
        }
        if (!cur.isEmpty()) lines.add(cur.toString());

        for (int li = 0; li < lines.size(); li++) {
            M((li == 0 ? prefix : "            ") + lines.get(li));
        }
    }

    private void addWrappedPolyLine(String prefix, String poly) {
        Font f = frF();
        FontMetrics fm = getFontMetrics(f);
        int prefW  = fm.stringWidth(prefix);
        int avail  = Math.max(vpWidth - prefW - 10, 100);
        int availC = Math.max(vpWidth - fm.stringWidth("            ") - 10, 100);

        List<String> tokens = new ArrayList<>();
        List<String> seps   = new ArrayList<>();
        int pos = 0;
        String s = poly;
        while (true) {
            int ip = s.indexOf(" + ", pos);
            int im = s.indexOf(" \u2212 ", pos);
            int next = -1; String sep = "";
            if (ip >= 0 && (im < 0 || ip <= im)) { next = ip; sep = " + "; }
            else if (im >= 0) { next = im; sep = " \u2212 "; }
            if (next < 0) { tokens.add(s.substring(pos)); break; }
            tokens.add(s.substring(pos, next));
            seps.add(sep);
            pos = next + sep.length();
        }

        List<String> lines = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        int curW = 0;
        for (int i = 0; i < tokens.size(); i++) {
            String tok = tokens.get(i);
            String withSep = tok + (i < seps.size() ? seps.get(i) : "");
            int tw  = fm.stringWidth(withSep);
            int lim = lines.isEmpty() ? avail : availC;
            if (curW + tw > lim && curW > 0) {
                lines.add(cur.toString()); cur = new StringBuilder(); curW = 0;
            }
            cur.append(withSep); curW += tw;
        }
        if (!cur.isEmpty()) lines.add(cur.toString());

        for (int li = 0; li < lines.size(); li++) {
            M((li == 0 ? prefix : "            ") + lines.get(li));
        }
    }

    private LagrangeCalculations.Rat[] pmul(LagrangeCalculations.Rat[] p, LagrangeCalculations.Rat c) {
        LagrangeCalculations.Rat[] r = new LagrangeCalculations.Rat[p.length + 1];
        for (int i = 0; i < r.length; i++) r[i] = LagrangeCalculations.Rat.ZERO;
        for (int i = 0; i < p.length; i++) {
            r[i + 1] = r[i + 1].add(p[i]);
            r[i]     = r[i].add(p[i].mul(c));
        }
        return r;
    }

    private String ps(LagrangeCalculations.Rat[] poly) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (int k = poly.length - 1; k >= 0; k--) {
            LagrangeCalculations.Rat c = poly[k];
            if (c.isZero()) continue;
            boolean neg = c.isNeg();
            LagrangeCalculations.Rat a = neg ? c.negate() : c;
            if (!first) sb.append(neg ? " \u2212 " : " + ");
            else if (neg) sb.append("\u2212");
            if (k == 0 || !a.equals(LagrangeCalculations.Rat.ONE)) sb.append(rs(a));
            if (k == 1) sb.append("x");
            else if (k > 1) sb.append("x").append(LagrangeCalculations.toSuperscript(k));
            first = false;
        }
        return sb.isEmpty() ? "0" : sb.toString();
    }

    private String rs(LagrangeCalculations.Rat r) {
        LagrangeCalculations.Rat a = r.isNeg() ? r.negate() : r;
        String sign = r.isNeg() ? "\u2212" : "";
        return a.d().equals(BigInteger.ONE) ? sign + a.n() : sign + a.n() + "/" + a.d();
    }

    private String fd(double d) {
        if (Math.abs(d) < 1e-15) return "0";
        if (Math.abs(d - Math.round(d)) < 1e-9) return String.valueOf(Math.round(d));
        return String.valueOf(d);
    }

    private String sub(int i) { return LagrangeCalculations.toSubscript(i); }

    private class IdxLinePanel extends JPanel {
        final String pre1, mid1, mid2, suf;
        final int i1, i2, i3;

        IdxLinePanel(String pre1, int i1, String mid1, int i2, String mid2, int i3, String suf) {
            this.pre1 = pre1; this.i1 = i1; this.mid1 = mid1;
            this.i2   = i2;   this.mid2 = mid2; this.i3 = i3; this.suf = suf;
            setOpaque(false);
            Font f = frF();
            FontMetrics fm = getFontMetrics(f);
            int h = fm.getHeight() + 8;
            setPreferredSize(new Dimension(1200, h));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, h));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Font f = frF();
            Font fs = f.deriveFont(f.getSize() * 0.70f);
            FontMetrics fm  = g2.getFontMetrics(f);
            FontMetrics fms = g2.getFontMetrics(fs);
            int base = fm.getAscent() + 4;
            int subY = base + fm.getDescent();
            int x = 0;

            g2.setFont(f); g2.setColor(ThemeManager.getTextColor());
            g2.drawString(pre1, x, base); x += fm.stringWidth(pre1);
            if (i1 >= 0) { x = drawSub(g2, fs, fms, x, subY, i1); g2.setFont(f); g2.setColor(ThemeManager.getTextColor()); }
            g2.drawString(mid1, x, base); x += fm.stringWidth(mid1);
            if (i2 >= 0) { x = drawSub(g2, fs, fms, x, subY, i2); g2.setFont(f); g2.setColor(ThemeManager.getTextColor()); }
            g2.drawString(mid2, x, base); x += fm.stringWidth(mid2);
            if (i3 >= 0) { x = drawSub(g2, fs, fms, x, subY, i3); g2.setFont(f); g2.setColor(ThemeManager.getTextColor()); }
            g2.drawString(suf, x, base);
        }

        private int drawSub(Graphics2D g2, Font fs, FontMetrics fms, int x, int y, int idx) {
            g2.setFont(fs);
            g2.setColor(ThemeManager.getAccentColor());
            String s = String.valueOf(idx);
            g2.drawString(s, x, y);
            return x + fms.stringWidth(s);
        }
    }

    private class BasisHeaderPanel extends JPanel {
        final int idx;

        BasisHeaderPanel(int idx) {
            this.idx = idx;
            setOpaque(false);
            Font f = sF();
            FontMetrics fm = getFontMetrics(f);
            int h = fm.getHeight() + 12;
            setPreferredSize(new Dimension(1200, h));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, h));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Font f  = sF();
            Font fs = f.deriveFont(f.getSize() * 0.68f);
            FontMetrics fm  = g2.getFontMetrics(f);
            FontMetrics fms = g2.getFontMetrics(fs);
            int base = fm.getAscent() + 5;
            int subY = base + fm.getDescent();
            int x = 8;

            g2.setColor(ThemeManager.getAccentColor());
            g2.setFont(f);
            String pre = "B\u00E1zick\u00FD polyn\u00F3m   l";
            g2.drawString(pre, x, base); x += fm.stringWidth(pre);
            g2.setFont(fs);
            String si = String.valueOf(idx);
            g2.drawString(si, x, subY); x += fms.stringWidth(si);
            g2.setFont(f);
            g2.drawString("(x):", x, base);
        }
    }

    private class DefinitionFracPanel extends JPanel {

        DefinitionFracPanel() {
            setOpaque(false);
            recalcSize();
        }

        private void recalcSize() {
            Font f    = frF();
            Font fsm  = f.deriveFont(f.getSize() * 0.62f);
            FontMetrics fm   = getFontMetrics(f);
            FontMetrics fmsm = getFontMetrics(fsm);
            int lineH = fm.getHeight();
            int subH  = fmsm.getHeight();
            int h = 10 + subH + lineH + 8 + lineH + subH + 10;
            setPreferredSize(new Dimension(900, h));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, h));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Font f    = frF();
            Font fsm  = f.deriveFont(f.getSize() * 0.62f);
            Font fsub = f.deriveFont(f.getSize() * 0.68f);
            FontMetrics fm    = g2.getFontMetrics(f);
            FontMetrics fmsm  = g2.getFontMetrics(fsm);
            FontMetrics fmsub = g2.getFontMetrics(fsub);

            int pad   = 10;

            int subAboveY = pad + fmsm.getAscent();
            int numBL     = subAboveY + fmsm.getDescent() + 2 + fm.getAscent();
            int barY      = numBL + fm.getDescent() + 5;
            int denBL     = barY + 5 + fm.getAscent();
            int subBelowY = denBL + fm.getDescent() + 2 + fmsm.getAscent();
            int midY      = (numBL + denBL) / 2 + 1;

            String prodSym    = "\u220F";
            String numBracket = "(x \u2212 x\u2C7C)";
            String denBracket = "(x\u1D62 \u2212 x\u2C7C)";
            String condAbove  = "j=0..n";
            String condBelow  = "j\u2260i";

            int prodW   = fm.stringWidth(prodSym) + 4;
            int condAbW = fmsm.stringWidth(condAbove);
            int condBlW = fmsm.stringWidth(condBelow);
            int nW      = fm.stringWidth(numBracket);
            int dW      = fm.stringWidth(denBracket);
            int fracW   = Math.max(nW, dW) + 20;

            int x = 16;
            String prefA = "   l";
            String prefB = "(x)  =  ";
            g2.setFont(f); g2.setColor(ThemeManager.getTextColor());
            g2.drawString(prefA, x, midY); x += fm.stringWidth(prefA);
            g2.setFont(fsub); g2.setColor(ThemeManager.getAccentColor());
            g2.drawString("i", x, midY + fm.getDescent()); x += fmsub.stringWidth("i");
            g2.setFont(f); g2.setColor(ThemeManager.getTextColor());
            g2.drawString(prefB, x, midY); x += fm.stringWidth(prefB);

            int prodX = x;
            g2.setFont(f); g2.setColor(ThemeManager.getAccentColor());
            g2.drawString(prodSym, prodX, midY + fm.getAscent() / 4);

            g2.setFont(fsm); g2.setColor(ThemeManager.getTextColor());
            g2.drawString(condAbove, prodX + (prodW - condAbW) / 2, subAboveY);
            g2.drawString(condBelow, prodX + (prodW - condBlW) / 2, subBelowY);

            int fracX = prodX + prodW + 4;
            g2.setFont(f); g2.setColor(ThemeManager.getAccentColor());
            g2.drawString(numBracket, fracX + (fracW - nW) / 2, numBL);
            g2.setColor(ThemeManager.getTextColor());
            g2.setStroke(new BasicStroke(2f));
            g2.drawLine(fracX, barY, fracX + fracW, barY);
            g2.setFont(f); g2.setColor(ThemeManager.getAccentColor());
            g2.drawString(denBracket, fracX + (fracW - dW) / 2, denBL);
            g2.setFont(f); g2.setColor(ThemeManager.getTextColor());
            g2.drawString("   (j \u2260 i,  j = 0,1,\u2026,n)", fracX + fracW + 10, midY);
        }
    }

    private class BasisResultPanel extends JPanel {
        final int idx;
        final String num, den;
        final boolean neg;

        BasisResultPanel(int idx, String num, String den, boolean neg) {
            this.idx = idx; this.num = num; this.den = den; this.neg = neg;
            setLayout(new BorderLayout());
            setOpaque(false);
            setAlignmentX(Component.LEFT_ALIGNMENT);

            Font f   = frF();
            Font fs  = f.deriveFont(f.getSize() * 0.70f);
            FontMetrics fm  = getFontMetrics(f);
            FontMetrics fms = getFontMetrics(fs);
            int lH    = fm.getHeight();
            int fH    = 10 + lH + 8 + lH + 14;
            int lblW  = fm.stringWidth("   l") + fms.stringWidth(String.valueOf(idx)) + fm.stringWidth("(x)  =  ");
            int nW    = fm.stringWidth(num), dW = fm.stringWidth(den);
            int bW    = Math.max(nW, dW) + 20;
            int sW    = neg ? fm.stringWidth("\u2212  ") : 0;
            int totalW = lblW + sW + bW + 50;

            FracCanvas canvas = new FracCanvas(idx, num, den, neg, fH, totalW);

            if (!needHorizontalScroll(totalW, vpWidth)) {
                canvas.setPreferredSize(new Dimension(totalW, fH));
                canvas.setMaximumSize(new Dimension(Integer.MAX_VALUE, fH));
                add(canvas, BorderLayout.CENTER);
                setPreferredSize(new Dimension(100, fH));
                setMaximumSize(new Dimension(Integer.MAX_VALUE, fH));
            } else {
                canvas.setMinimumSize(new Dimension(totalW, fH));
                JScrollPane hs = new JScrollPane(canvas,
                        JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                        JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
                hs.setBorder(BorderFactory.createEmptyBorder());
                hs.getViewport().setBackground(ThemeManager.getSecondaryBackground());
                hs.setPreferredSize(new Dimension(vpWidth - 10, fH + 22));
                hs.setMaximumSize(new Dimension(Integer.MAX_VALUE, fH + 22));
                add(hs, BorderLayout.CENTER);
                setPreferredSize(new Dimension(100, fH + 22));
                setMaximumSize(new Dimension(Integer.MAX_VALUE, fH + 22));
            }
        }
    }

    private class FracCanvas extends JPanel {
        final int idx;
        final String num, den;
        final boolean neg;
        final int fH, totalW;

        FracCanvas(int idx, String num, String den, boolean neg, int fH, int totalW) {
            this.idx    = idx; this.num  = num; this.den = den;
            this.neg    = neg; this.fH   = fH;  this.totalW = totalW;
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            setBackground(ThemeManager.getSecondaryBackground());
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Font f   = frF();
            Font fs  = f.deriveFont(f.getSize() * 0.70f);
            FontMetrics fm  = g2.getFontMetrics(f);
            FontMetrics fms = g2.getFontMetrics(fs);
            int lH  = fm.getHeight();
            int pad = 10;

            int numBL = pad + fm.getAscent();
            int barY  = numBL + fm.getDescent() + 5;
            int denBL = barY + 5 + fm.getAscent();
            int midY  = (numBL + barY) / 2 + 1;

            int nW = fm.stringWidth(num), dW = fm.stringWidth(den);
            int bW = Math.max(nW, dW) + 20;

            int x = 6;
            g2.setFont(f); g2.setColor(ThemeManager.getTextColor());
            g2.drawString("   l", x, midY); x += fm.stringWidth("   l");
            g2.setFont(fs); g2.setColor(ThemeManager.getAccentColor());
            String si = String.valueOf(idx);
            g2.drawString(si, x, midY + fm.getDescent()); x += fms.stringWidth(si);
            g2.setFont(f); g2.setColor(ThemeManager.getTextColor());
            g2.drawString("(x)  =  ", x, midY); x += fm.stringWidth("(x)  =  ");
            if (neg) { g2.drawString("\u2212  ", x, midY); x += fm.stringWidth("\u2212  "); }

            g2.setFont(f); g2.setColor(ThemeManager.getAccentColor());
            g2.drawString(num, x + (bW - nW) / 2, numBL);
            g2.setColor(ThemeManager.getTextColor());
            g2.setStroke(new BasicStroke(2f));
            g2.drawLine(x, barY, x + bW, barY);
            g2.setFont(f); g2.setColor(ThemeManager.getAccentColor());
            g2.drawString(den, x + (bW - dW) / 2, denBL);
        }
    }

    private class AlignedFractionsPanel extends JPanel {
        private final List<LagrangeCalculations.VerticalFraction> frs;
        private int cachedH = 80;

        AlignedFractionsPanel(List<LagrangeCalculations.VerticalFraction> frs) {
            this.frs = frs;
            setOpaque(false);
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        @Override
        public Dimension getPreferredSize() { return new Dimension(100, cachedH); }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (frs == null || frs.isEmpty()) return;
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Font fnt = frF();
            g2.setFont(fnt);
            FontMetrics fm = g2.getFontMetrics(fnt);
            int lH = fm.getHeight(), fH = lH * 2 + 14, lY = lH + 5, eqB = lY + 2;

            String lbl = "   L(x)  =  ";
            int lblW = fm.stringWidth(lbl);
            int pw         = vpWidth;
            int availFirst = Math.max(pw - lblW - 20, 80);
            int availCont  = Math.max(pw - 20, 80);
            List<List<Integer>> lines = splitFracs(fm, availFirst, availCont);

            int totH = 0;
            for (int li = 0; li < lines.size(); li++) {
                int yB = totH;
                if (li == 0) {
                    g2.setFont(fnt); g2.setColor(ThemeManager.getTextColor());
                    g2.drawString(lbl, 0, yB + eqB);
                }
                int x = lblW;
                for (int ki = 0; ki < lines.get(li).size(); ki++) {
                    int fi = lines.get(li).get(ki);
                    LagrangeCalculations.VerticalFraction f = frs.get(fi);
                    boolean first = (li == 0 && ki == 0);
                    g2.setFont(fnt); fm = g2.getFontMetrics(); g2.setColor(ThemeManager.getTextColor());
                    if (!first) {
                        String sign = f.isNegative() ? " \u2212 " : " + ";
                        g2.drawString(sign, x, yB + eqB); x += fm.stringWidth(sign);
                    } else if (f.isNegative()) {
                        g2.drawString("\u2212 ", x, yB + eqB); x += fm.stringWidth("\u2212 ");
                    }
                    int nw = fm.stringWidth(f.numerator()), dw = fm.stringWidth(f.denominator());
                    int mw = Math.max(nw, dw) + 12;
                    g2.setColor(ThemeManager.getAccentColor());
                    g2.drawString(f.numerator(), x + (mw - nw) / 2, yB + lY - 3);
                    g2.setColor(ThemeManager.getTextColor());
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawLine(x, yB + lY, x + mw, yB + lY);
                    g2.setColor(ThemeManager.getAccentColor());
                    g2.drawString(f.denominator(), x + (mw - dw) / 2, yB + lY + lH + 3);
                    x += mw;
                }
                totH += fH + 20;
            }

            int nh = Math.max(totH + 12, 60);
            if (nh != cachedH) {
                cachedH = nh;
                SwingUtilities.invokeLater(() -> {
                    setMaximumSize(new Dimension(Integer.MAX_VALUE, cachedH));
                    revalidate();
                    contentPanel.revalidate();
                });
            }
        }

        private List<List<Integer>> splitFracs(FontMetrics fm, int availFirst, int availCont) {
            List<List<Integer>> lines = new ArrayList<>();
            List<Integer> cur = new ArrayList<>();
            int curW = 0;
            for (int i = 0; i < frs.size(); i++) {
                LagrangeCalculations.VerticalFraction f = frs.get(i);
                int fw = Math.max(fm.stringWidth(f.numerator()), fm.stringWidth(f.denominator())) + 12;
                int sw = (i == 0 && !f.isNegative()) ? 0 : fm.stringWidth(f.isNegative() ? " \u2212 " : " + ");
                int avail = lines.isEmpty() ? availFirst : availCont;
                if (curW + sw + fw > avail && !cur.isEmpty()) {
                    lines.add(cur); cur = new ArrayList<>(); curW = 0;
                    sw = fm.stringWidth(f.isNegative() ? " \u2212 " : " + ");
                }
                cur.add(i); curW += sw + fw;
            }
            if (!cur.isEmpty()) lines.add(cur);
            return lines;
        }
    }

    public void applyTheme() {
        setBackground(ThemeManager.getMainBackground());
        int fs = ThemeManager.getBaseFontSize();
        title.setFont(new Font("Courier New", Font.BOLD, fs + 6));
        title.setForeground(ThemeManager.getAccentColor());
        contentPanel.setBackground(ThemeManager.getSecondaryBackground());
        scroll.setBorder(BorderFactory.createLineBorder(ThemeManager.getBorderColor()));
        scroll.getViewport().setBackground(ThemeManager.getSecondaryBackground());
        backBtn.setBackground(ThemeManager.getAccentColor());
        backBtn.setForeground(Color.BLACK);
        backBtn.setFont(new Font("Courier New", Font.BOLD, fs + 2));
        backBtn.setOpaque(true);
        backBtn.setContentAreaFilled(true);
        backBtn.setBorderPainted(false);
        if (lastPoints != null) SwingUtilities.invokeLater(this::rebuild);
    }
}