package org.example;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class FractionsPanel extends JPanel {

    private List<LagrangeCalculations.VerticalFraction> fractions;
    private final Font fractionFont = new Font("Monospaced", Font.BOLD, 14);

    public FractionsPanel() {
        setLayout(new WrapLayout(FlowLayout.LEFT, 8, 8));
        setOpaque(true);
    }

    public void setFractions(List<LagrangeCalculations.VerticalFraction> fractions) {
        this.fractions = fractions;
        removeAll();

        if (fractions == null || fractions.isEmpty()) {
            revalidate();
            repaint();
            return;
        }

        for (int i = 0; i < fractions.size(); i++) {
            if (i > 0) {
                JLabel plusLabel = new JLabel(" + ");
                plusLabel.setFont(new Font("Monospaced", Font.BOLD, 16));
                plusLabel.setForeground(ThemeManager.getTextColor());
                add(plusLabel);
            }
            add(createFractionComponent(fractions.get(i)));
        }

        revalidate();
        repaint();
    }

    private JPanel createFractionComponent(LagrangeCalculations.VerticalFraction fraction) {
        JPanel fractionPanel = new JPanel();
        fractionPanel.setLayout(new BoxLayout(fractionPanel, BoxLayout.Y_AXIS));
        fractionPanel.setOpaque(false);
        fractionPanel.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));

        String num = fraction.numerator();
        String den = fraction.denominator();

        JLabel numeratorLabel = new JLabel(num);
        numeratorLabel.setFont(fractionFont);
        numeratorLabel.setForeground(ThemeManager.getAccentColor());
        numeratorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        int width = Math.max(
                getFontMetrics(fractionFont).stringWidth(num),
                getFontMetrics(fractionFont).stringWidth(den)
        ) + 10;

        FractionLinePanel linePanel = new FractionLinePanel(width, fraction.isNegative());
        linePanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel denominatorLabel = new JLabel(den);
        denominatorLabel.setFont(fractionFont);
        denominatorLabel.setForeground(ThemeManager.getAccentColor());
        denominatorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        fractionPanel.add(numeratorLabel);
        fractionPanel.add(linePanel);
        fractionPanel.add(denominatorLabel);

        return fractionPanel;
    }

    private static class FractionLinePanel extends JPanel {
        private final int width;
        private final boolean hasMinusSign;

        FractionLinePanel(int width, boolean hasMinusSign) {
            this.width = width + (hasMinusSign ? 20 : 10);
            this.hasMinusSign = hasMinusSign;
            setPreferredSize(new Dimension(this.width, 4));
            setMaximumSize(new Dimension(this.width, 4));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(ThemeManager.getAccentColor());
            g2d.setStroke(new BasicStroke(2.5f));
            int startX = hasMinusSign ? 20 : 5;
            int endX = width - 5;
            g2d.drawLine(startX, 2, endX, 2);
            if (hasMinusSign) {
                g2d.drawLine(3, 2, 15, 2);
            }
        }
    }

    public void applyTheme() {
        setBackground(ThemeManager.getSecondaryBackground());
        if (fractions != null) {
            setFractions(fractions);
        }
    }

    private static class WrapLayout extends FlowLayout {

        WrapLayout(int align, int hgap, int vgap) {
            super(align, hgap, vgap);
        }

        @Override
        public Dimension preferredLayoutSize(Container target) {
            return layoutSize(target, true);
        }

        @Override
        public Dimension minimumLayoutSize(Container target) {
            Dimension minimum = layoutSize(target, false);
            minimum.width -= (getHgap() + 1);
            return minimum;
        }

        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getSize().width;
                if (targetWidth == 0) targetWidth = Integer.MAX_VALUE;

                int hgap = getHgap();
                int vgap = getVgap();
                Insets insets = target.getInsets();
                int horizontalInsetsAndGap = insets.left + insets.right + (hgap * 2);
                int maxWidth = targetWidth - horizontalInsetsAndGap;

                Dimension dim = new Dimension(0, 0);
                int rowWidth = 0;
                int rowHeight = 0;

                for (int i = 0; i < target.getComponentCount(); i++) {
                    Component m = target.getComponent(i);
                    if (m.isVisible()) {
                        Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                        if (rowWidth + d.width > maxWidth) {
                            addRow(dim, rowWidth, rowHeight);
                            rowWidth = 0;
                            rowHeight = 0;
                        }
                        if (rowWidth != 0) rowWidth += hgap;
                        rowWidth += d.width;
                        rowHeight = Math.max(rowHeight, d.height);
                    }
                }

                addRow(dim, rowWidth, rowHeight);
                dim.width += horizontalInsetsAndGap;
                dim.height += insets.top + insets.bottom + vgap * 2;

                Container scrollPane = SwingUtilities.getAncestorOfClass(JScrollPane.class, target);
                if (scrollPane != null && target.isValid()) {
                    dim.width -= (hgap + 1);
                }
                return dim;
            }
        }

        private void addRow(Dimension dim, int rowWidth, int rowHeight) {
            dim.width = Math.max(dim.width, rowWidth);
            if (dim.height > 0) dim.height += getVgap();
            dim.height += rowHeight;
        }
    }
}