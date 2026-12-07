package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Point2D;
import java.util.List;

public class LagrangeCalculator extends JFrame {

    private final CardLayout cardLayout;
    private final JPanel mainPanel;
    private final CalculatorPanel calculatorPanel;
    private final DetailsPanel detailsPanel;
    private final JPanel topBar;

    public LagrangeCalculator() {
        setTitle("Lagrangeov kalkulátor");
        setSize(1400, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        topBar = buildTopBar();
        add(topBar, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        calculatorPanel = new CalculatorPanel(this);
        detailsPanel = new DetailsPanel(this);
        mainPanel.add(calculatorPanel, "calculator");
        mainPanel.add(detailsPanel, "details");
        add(mainPanel, BorderLayout.CENTER);

        applyTheme();
        setVisible(true);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 6));

        Font bold  = new Font("Courier New", Font.BOLD, 14);
        Font plain = new Font("Courier New", Font.PLAIN, 13);

        JLabel lblTheme = new JLabel("Téma:");
        lblTheme.setFont(bold);
        bar.add(lblTheme);

        ButtonGroup grp = new ButtonGroup();
        for (ThemeManager.Theme t : ThemeManager.Theme.values()) {
            JRadioButton rb = new JRadioButton(t.getDisplayName());
            rb.setFont(plain);
            rb.setOpaque(false);
            rb.setSelected(ThemeManager.getTheme() == t);
            grp.add(rb);
            bar.add(rb);
            rb.addActionListener(e -> { ThemeManager.setTheme(t); applyTheme(); });
        }

        JLabel div = new JLabel("   │   ");
        div.setFont(bold);
        bar.add(div);

        JLabel szLbl = new JLabel("Veľkosť textu:  " + ThemeManager.getBaseFontSize() + " pt");
        szLbl.setFont(bold);

        JButton minus = tinyBtn("−");
        JButton plus  = tinyBtn("+");

        minus.addActionListener(e -> {
            int s = Math.max(10, ThemeManager.getBaseFontSize() - 1);
            ThemeManager.setBaseFontSize(s);
            szLbl.setText("Veľkosť textu:  " + s + " pt");
            applyTheme();
        });
        plus.addActionListener(e -> {
            int s = Math.min(28, ThemeManager.getBaseFontSize() + 1);
            ThemeManager.setBaseFontSize(s);
            szLbl.setText("Veľkosť textu:  " + s + " pt");
            applyTheme();
        });

        bar.add(minus);
        bar.add(szLbl);
        bar.add(plus);

        return bar;
    }

    private JButton tinyBtn(String txt) {
        JButton b = new JButton(txt);
        b.setFont(new Font("Courier New", Font.BOLD, 15));
        b.setPreferredSize(new Dimension(34, 26));
        b.setFocusPainted(false);
        b.setMargin(new Insets(0, 0, 0, 0));
        return b;
    }

    public void applyTheme() {
        Color bg   = ThemeManager.getPanelBackground();
        Color fg   = ThemeManager.getTextColor();
        Color acc  = ThemeManager.getAccentColor();
        Color bord = ThemeManager.getBorderColor();

        topBar.setBackground(bg);
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, bord));
        for (Component c : topBar.getComponents()) {
            if (c instanceof JLabel lbl)      { lbl.setForeground(fg); lbl.setBackground(bg); }
            if (c instanceof JRadioButton rb) { rb.setForeground(fg); rb.setBackground(bg); }
            if (c instanceof JButton btn) {
                btn.setBackground(acc);
                btn.setForeground(Color.BLACK);
                btn.setOpaque(true);
                btn.setBorderPainted(false);
            }
        }

        mainPanel.setBackground(ThemeManager.getMainBackground());
        calculatorPanel.applyTheme();
        detailsPanel.applyTheme();
        SwingUtilities.updateComponentTreeUI(this);
    }

    public void showCalculator() { cardLayout.show(mainPanel, "calculator"); }

    public void showDetails(List<Point2D.Double> points, LagrangeCalculations.NodeDistribution dist) {
        detailsPanel.setDetailsData(points, dist);
        cardLayout.show(mainPanel, "details");
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(LagrangeCalculator::new);
    }
}