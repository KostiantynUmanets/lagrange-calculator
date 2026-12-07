package org.example;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public class CalculatorPanel extends JPanel {

    private final LagrangeCalculator parent;
    private final List<Point2D.Double> points = new ArrayList<>();

    private JTable dataTable;
    private DefaultTableModel tableModel;
    private final JComboBox<Integer> pointCountBox;
    private final JButton calculateBtn;
    private final JButton detailsBtn;
    private final JButton clearBtn;
    private final JButton resultBtn;

    private final FractionsPanel fractionsPanel;
    private final JScrollPane resultScroll;
    private final GraphPanel graphPanel;

    private final JPanel inputPanel;
    private final JPanel rightPanel;
    private final JLabel lblCount;
    private final JScrollPane tableScroll;

    private final Font courierBold = new Font("Courier New", Font.BOLD, 16);
    private final Font tableFont   = new Font("Dialog", Font.PLAIN, 15);

    public CalculatorPanel(LagrangeCalculator parent) {
        this.parent = parent;
        setLayout(new BorderLayout(15, 15));
        setBackground(ThemeManager.getMainBackground());
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        inputPanel = new JPanel(new BorderLayout(10, 10));
        inputPanel.setPreferredSize(new Dimension(380, 0));

        JPanel countPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        countPanel.setOpaque(false);
        lblCount = new JLabel("Počet bodov:");
        lblCount.setFont(courierBold);

        Integer[] counts = new Integer[19];
        for (int i = 0; i < counts.length; i++) counts[i] = i + 2;
        pointCountBox = new JComboBox<>(counts);
        pointCountBox.setFont(courierBold);
        pointCountBox.setSelectedItem(5);
        pointCountBox.addActionListener(e -> updateTableStructure());

        countPanel.add(lblCount);
        countPanel.add(pointCountBox);
        inputPanel.add(countPanel, BorderLayout.NORTH);

        setupTable();
        tableScroll = new JScrollPane(dataTable);
        inputPanel.add(tableScroll, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        buttonPanel.setOpaque(false);

        clearBtn = new JButton("VYMAZAŤ DÁTA");
        clearBtn.setFont(courierBold);
        clearBtn.setPreferredSize(new Dimension(0, 45));
        clearBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clearBtn.addActionListener(e -> clearTableData());

        calculateBtn = new JButton("VYPOČÍTAŤ");
        calculateBtn.setFont(courierBold);
        calculateBtn.setPreferredSize(new Dimension(0, 45));
        calculateBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        calculateBtn.addActionListener(e -> calculateInterpolation());

        buttonPanel.add(clearBtn);
        buttonPanel.add(calculateBtn);
        inputPanel.add(buttonPanel, BorderLayout.SOUTH);

        rightPanel = new JPanel(new BorderLayout(10, 10));
        graphPanel = new GraphPanel();
        rightPanel.add(graphPanel, BorderLayout.CENTER);

        JPanel overlayBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        overlayBtns.setOpaque(false);

        detailsBtn = new JButton("Postup riešenia");
        detailsBtn.setFont(courierBold);
        detailsBtn.addActionListener(e -> showDetailsPanel());

        resultBtn = new JButton("Výsledok L(x)");
        resultBtn.setFont(courierBold);
        resultBtn.addActionListener(e -> showResultPopup());

        overlayBtns.add(resultBtn);
        overlayBtns.add(detailsBtn);
        rightPanel.add(overlayBtns, BorderLayout.SOUTH);

        fractionsPanel = new FractionsPanel();
        resultScroll = new JScrollPane(fractionsPanel);

        add(inputPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);

        updateTableStructure();
        applyTheme();
    }

    private void showResultPopup() {
        if (points.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Najprv zadajte body a kliknite VYPOČÍTAŤ",
                    "Upozornenie", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this),
                "Výsledok L(x)", Dialog.ModalityType.MODELESS);
        dlg.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int maxW = (int) (screen.width * 0.92);
        int maxH = (int) (screen.height * 0.80);

        BigFractionPanel bfp = new BigFractionPanel();
        bfp.setPolynomial(points);

        Dimension pref = bfp.getPreferredSize();
        int padding = 40;
        int btnH    = 56;
        int dlgW    = Math.min(maxW, Math.max(460, pref.width + padding));
        int dlgH    = Math.min(maxH, pref.height + btnH + padding + 10);
        dlgH = Math.max(dlgH, 160);

        JScrollPane sp = new JScrollPane(bfp);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        sp.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        sp.getViewport().setBackground(ThemeManager.getSecondaryBackground());
        sp.setBorder(BorderFactory.createLineBorder(ThemeManager.getBorderColor()));

        JPanel bot = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8));
        bot.setBackground(ThemeManager.getMainBackground());
        bot.add(createCloseButton(dlg));

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBackground(ThemeManager.getMainBackground());
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 6, 10));
        content.add(sp, BorderLayout.CENTER);
        content.add(bot, BorderLayout.SOUTH);

        dlg.setContentPane(content);
        dlg.setSize(dlgW, dlgH);
        dlg.setLocationRelativeTo(SwingUtilities.getWindowAncestor(this));
        dlg.setVisible(true);
    }

    private JButton createCloseButton(JDialog dlg) {
        JButton closeBtn = new JButton("Zavrieť");
        closeBtn.setFont(new Font("Courier New", Font.BOLD, Math.max(18, ThemeManager.getBaseFontSize() + 2)));
        closeBtn.setBackground(ThemeManager.getAccentColor());
        closeBtn.setForeground(Color.BLACK);
        closeBtn.setFocusPainted(false);
        closeBtn.setBorderPainted(false);
        closeBtn.setOpaque(true);
        closeBtn.setPreferredSize(new Dimension(220, 56));
        closeBtn.addActionListener(e -> dlg.dispose());
        return closeBtn;
    }

    private void clearTableData() {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            tableModel.setValueAt("", i, 1);
            tableModel.setValueAt("", i, 2);
        }
        fractionsPanel.setFractions(null);
        points.clear();
        graphPanel.clearData();
    }

    private void calculateInterpolation() {
        if (dataTable.isEditing()) dataTable.getCellEditor().stopCellEditing();
        try {
            points.clear();
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                Object xO = tableModel.getValueAt(i, 1);
                Object yO = tableModel.getValueAt(i, 2);

                if (xO == null || xO.toString().trim().isEmpty())
                    throw new IllegalArgumentException("Prázdna x v P" + LagrangeCalculations.toSubscript(i));
                if (yO == null || yO.toString().trim().isEmpty())
                    throw new IllegalArgumentException("Prázdna y v P" + LagrangeCalculations.toSubscript(i));

                double x = parseDoubleSafe(xO.toString(), "x", i);
                double y = parseDoubleSafe(yO.toString(), "y", i);

                for (Point2D.Double p : points)
                    if (Math.abs(p.x - x) < 1e-12)
                        throw new IllegalArgumentException("Duplicitná x=" + x);

                points.add(new Point2D.Double(x, y));
            }

            List<LagrangeCalculations.VerticalFraction> frs =
                    LagrangeCalculations.generateVerticalFractions(points);
            fractionsPanel.setFractions(frs);

            SwingUtilities.invokeLater(() -> {
                graphPanel.setPoints(points, null);
                showResultPopup();
            });

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Chyba vstupu", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Neočakávaná chyba:\n" + ex.getMessage(), "Chyba", JOptionPane.ERROR_MESSAGE);
        }
    }

    private double parseDoubleSafe(String val, String axis, int idx) {
        try {
            return Double.parseDouble(val.replace(",", "."));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Neplatná " + axis + " v P" + LagrangeCalculations.toSubscript(idx) + ": \"" + val + "\"");
        }
    }

    public void applyTheme() {
        Color mainBg    = ThemeManager.getMainBackground();
        Color panelBg   = ThemeManager.getPanelBackground();
        Color textCol   = ThemeManager.getTextColor();
        Color accent    = ThemeManager.getAccentColor();
        Color borderCol = ThemeManager.getBorderColor();

        setBackground(mainBg);
        styleCardPanel(inputPanel, "VSTUPNÉ DÁTA");
        styleCardPanel(rightPanel, "VIZUALIZÁCIA A VÝSLEDOK");
        lblCount.setForeground(textCol);

        JTableHeader header = dataTable.getTableHeader();
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(t, v, s, f, r, c);
                setBackground(panelBg);
                setForeground(textCol);
                setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, borderCol));
                setHorizontalAlignment(JLabel.CENTER);
                setFont(courierBold);
                return this;
            }
        });

        tableScroll.getViewport().setBackground(panelBg);
        tableScroll.setBorder(BorderFactory.createLineBorder(borderCol));
        fractionsPanel.applyTheme();
        resultScroll.getViewport().setBackground(ThemeManager.getSecondaryBackground());

        for (JButton btn : new JButton[]{calculateBtn, clearBtn, detailsBtn, resultBtn}) {
            btn.setBackground(accent);
            btn.setForeground(Color.BLACK);
            btn.setOpaque(true);
            btn.setContentAreaFilled(true);
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
        }

        graphPanel.applyTheme();
        revalidate();
        repaint();
    }

    private void styleCardPanel(JPanel panel, String title) {
        panel.setBackground(ThemeManager.getPanelBackground());
        TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(ThemeManager.getBorderColor()), title);
        tb.setTitleColor(ThemeManager.getTitleColor());
        tb.setTitleFont(courierBold);
        panel.setBorder(BorderFactory.createCompoundBorder(tb, BorderFactory.createEmptyBorder(10, 10, 10, 10)));
    }

    private void setupTable() {
        tableModel = new DefaultTableModel(new Object[]{"Bod", "x", "y"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return col != 0;
            }
        };

        dataTable = new JTable(tableModel);
        dataTable.setRowHeight(32);
        dataTable.setFont(tableFont);

        DefaultTableCellRenderer cr = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(t, v, s, f, r, c);
                setHorizontalAlignment(JLabel.CENTER);
                setFont(tableFont);
                if (!s) {
                    setForeground(ThemeManager.getTextColor());
                    setBackground(ThemeManager.getSecondaryBackground());
                }
                return this;
            }
        };

        for (int i = 0; i < 3; i++)
            dataTable.getColumnModel().getColumn(i).setCellRenderer(cr);

        dataTable.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(t, v, s, f, r, c);
                setHorizontalAlignment(JLabel.CENTER);
                setFont(new Font("Dialog", Font.BOLD, 15));
                if (!s) {
                    setBackground(ThemeManager.getPanelBackground());
                    setForeground(ThemeManager.getAccentColor());
                }
                return this;
            }
        });
    }

    private void updateTableStructure() {
        Integer sel = (Integer) pointCountBox.getSelectedItem();
        int nc  = sel != null ? sel : 5;
        int old = tableModel.getRowCount();
        if (nc > old) {
            for (int i = old; i < nc; i++)
                tableModel.addRow(new Object[]{"P" + LagrangeCalculations.toSubscript(i), "", ""});
        } else if (nc < old) {
            for (int i = old - 1; i >= nc; i--)
                tableModel.removeRow(i);
        }
    }

    private void showDetailsPanel() {
        if (points.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Najprv zadajte body a kliknite VYPOČÍTAŤ",
                    "Upozornenie", JOptionPane.WARNING_MESSAGE);
            return;
        }
        parent.showDetails(points, null);
    }
}