package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GraphPanel extends JPanel {

    private List<Point2D.Double> points = new ArrayList<>();
    private double[] baryW = null;
    private double viewMinX = -10, viewMaxX = 10;
    private double viewMinY = -10, viewMaxY = 10;
    private int panStartX;
    private int panStartY;
    private boolean isPanning = false;
    private boolean rungeWarning = false;

    public GraphPanel() {
        setBackground(ThemeManager.getGraphBackground());
        MouseAdapter ma = new MouseAdapter() {
            @Override public void mouseWheelMoved(MouseWheelEvent e)  { handleZoom(e); }
            @Override public void mousePressed(MouseEvent e) {
                panStartX = e.getX();
                panStartY = e.getY();
                isPanning = true;
                if (e.getClickCount() == 2) { fitView(); repaint(); }
            }
            @Override public void mouseDragged(MouseEvent e)  { doPan(e); }
            @Override public void mouseReleased(MouseEvent e) { isPanning = false; }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
        addMouseWheelListener(ma);
    }

    public void setPoints(List<Point2D.Double> pts, LagrangeCalculations.NodeDistribution dist) {
        setPoints(pts);
    }

    public void setPoints(List<Point2D.Double> pts) {
        this.points = new ArrayList<>(pts);
        this.points.sort(Comparator.comparingDouble(p -> p.x));
        baryW = (points.size() >= 2)
                ? LagrangeCalculations.computeBarycentricWeights(this.points)
                : null;
        detectRunge();
        fitView();
        repaint();
    }

    private void detectRunge() {
        rungeWarning = false;
        double rungeRatio;
        if (points.size() < 3 || baryW == null) return;

        double ptMinY = points.getFirst().y, ptMaxY = points.getFirst().y;
        for (Point2D.Double p : points) {
            ptMinY = Math.min(ptMinY, p.y);
            ptMaxY = Math.max(ptMaxY, p.y);
        }
        double ptRange  = Math.max(ptMaxY - ptMinY, Math.max(Math.abs(ptMaxY), 1e-12));
        double ptCenter = (ptMinY + ptMaxY) / 2.0;

        double minX = points.getFirst().x, maxX = points.getLast().x;
        double maxDev = 0;
        for (int i = 0; i <= 300; i++) {
            double x = minX + i * (maxX - minX) / 300.0;
            double y = eval(x);
            if (Double.isFinite(y)) maxDev = Math.max(maxDev, Math.abs(y - ptCenter));
        }
        rungeRatio = maxDev / (ptRange / 2.0);
        if (rungeRatio > 4.0 && points.size() >= 4) rungeWarning = true;
    }

    private void fitView() {
        if (points.isEmpty()) {
            viewMinX = -10; viewMaxX = 10;
            viewMinY = -10; viewMaxY = 10;
            return;
        }

        double xMin = points.getFirst().x, xMax = xMin;
        for (Point2D.Double p : points) {
            xMin = Math.min(xMin, p.x);
            xMax = Math.max(xMax, p.x);
        }
        double xSpan = Math.max(xMax - xMin, 1.0);
        viewMinX = xMin - xSpan * 0.15;
        viewMaxX = xMax + xSpan * 0.15;

        double ptMinY = Double.POSITIVE_INFINITY, ptMaxY = Double.NEGATIVE_INFINITY;
        for (Point2D.Double p : points) {
            ptMinY = Math.min(ptMinY, p.y);
            ptMaxY = Math.max(ptMaxY, p.y);
        }
        double ptSpan   = Math.max(ptMaxY - ptMinY, 1e-12);
        double yPadding = ptSpan * 0.2;
        double baseMinY = ptMinY - yPadding;
        double baseMaxY = ptMaxY + yPadding;

        double curveMinY = baseMinY, curveMaxY = baseMaxY;
        double xStep = (viewMaxX - viewMinX) / 150.0;
        for (int i = 0; i <= 150; i++) {
            double x = viewMinX + i * xStep;
            double y = eval(x);
            if (Double.isFinite(y)) {
                curveMinY = Math.min(curveMinY, y);
                curveMaxY = Math.max(curveMaxY, y);
            }
        }

        viewMinY = Math.min(baseMinY, curveMinY) - ptSpan * 0.1;
        viewMaxY = Math.max(baseMaxY, curveMaxY) + ptSpan * 0.1;
    }

    private double eval(double x) {
        if (points.size() < 2 || baryW == null) return Double.NaN;
        return LagrangeCalculations.evaluateBarycentricLagrange(x, points, baryW);
    }

    private double m2sx(double x)  { return (x - viewMinX) / (viewMaxX - viewMinX) * getWidth(); }
    private double m2sy(double y)  { return (1.0 - (y - viewMinY) / (viewMaxY - viewMinY)) * getHeight(); }
    private double s2mx(double sx) { return viewMinX + sx / getWidth()  * (viewMaxX - viewMinX); }
    private double s2my(double sy) { return viewMaxY - sy / getHeight() * (viewMaxY - viewMinY); }

    private void handleZoom(MouseWheelEvent e) {
        double factor = e.getWheelRotation() < 0 ? 0.8 : 1.25;
        double mx = s2mx(e.getX()), my = s2my(e.getY());

        double newSpanX = (viewMaxX - viewMinX) * factor;
        double newSpanY = (viewMaxY - viewMinY) * factor;

        // Не даём бесконечно уменьшаться (минимальный span)
        if (newSpanX < 1e-9 || newSpanY < 1e-9) return;
        // Не даём бесконечно увеличиваться (максимальный span)
        if (newSpanX > 1e15 || newSpanY > 1e15) return;

        viewMinX = mx + (viewMinX - mx) * factor; viewMaxX = mx + (viewMaxX - mx) * factor;
        viewMinY = my + (viewMinY - my) * factor; viewMaxY = my + (viewMaxY - my) * factor;
        repaint();
    }

    private void drawAxisLabels(Graphics2D g2) {
        int W = getWidth(), H = getHeight();
        Font axFont = ThemeManager.getRegularFont().deriveFont(Font.ITALIC,
                ThemeManager.getBaseFontSize() + 3f);
        g2.setFont(axFont);
        FontMetrics fm = g2.getFontMetrics(axFont);

        int axisY = clamp((int) m2sy(0), 0, H - 1);
        int axisX = clamp((int) m2sx(0), 0, W - 1);

        g2.setStroke(new BasicStroke(1.5f));
        int arrX = W - 8;
        int[] axXpts = {arrX, arrX - 9, arrX - 9};
        int[] axYpts = {axisY, axisY - 5, axisY + 5};
        g2.setColor(ThemeManager.getAxisColor());
        g2.fillPolygon(axXpts, axYpts, 3);

        g2.setColor(ThemeManager.getAccentColor());
        String xLbl = "x";
        g2.drawString(xLbl, W - fm.stringWidth(xLbl) - 10,
                clamp(axisY - 7, fm.getAscent() + 2, H - 5));

        int arrYtop = 8;
        int[] ayXpts = {axisX, axisX - 5, axisX + 5};
        int[] ayYpts = {arrYtop, arrYtop + 9, arrYtop + 9};
        g2.setColor(ThemeManager.getAxisColor());
        g2.fillPolygon(ayXpts, ayYpts, 3);

        g2.setColor(ThemeManager.getAccentColor());
        String yLbl = "y";
        int ylx = clamp(axisX + 5, 2, W - fm.stringWidth(yLbl) - 2);
        g2.drawString(yLbl, ylx, arrYtop + fm.getAscent() + 3);
    }

    private void doPan(MouseEvent e) {
        if (!isPanning) return;
        double dx = (e.getX() - panStartX) * (viewMaxX - viewMinX) / getWidth();
        double dy = (e.getY() - panStartY) * (viewMaxY - viewMinY) / getHeight();
        viewMinX -= dx; viewMaxX -= dx;
        viewMinY += dy; viewMaxY += dy;
        panStartX = e.getX();
        panStartY = e.getY();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getWidth() == 0 || getHeight() == 0) return;
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,    RenderingHints.VALUE_STROKE_PURE);

        drawGrid(g2);
        if (points.size() >= 2) drawFullCurve(g2, getWidth(), getHeight());
        drawPoints(g2);
        drawAxisLabels(g2);
        if (rungeWarning) drawRungeNotice(g2);
    }

    private void drawFullCurve(Graphics2D g2, int W, int H) {
        if (points.size() < 2 || baryW == null) return;

        g2.setColor(ThemeManager.getCurveColor());
        g2.setStroke(new BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // Допустимый диапазон экранных Y с запасом в 4 высоты экрана,
        // чтобы кривая плавно входила/выходила за края без артефактов.
        double syMin = -H * 4.0;
        double syMax =  H * 5.0;

        Path2D.Double path = new Path2D.Double();
        int samples = Math.max(W, 400);
        boolean moved = false;
        double prevSx = Double.NaN, prevSy = Double.NaN;

        for (int i = 0; i <= samples; i++) {
            double x = viewMinX + i * (viewMaxX - viewMinX) / samples;
            double y = eval(x);

            if (!Double.isFinite(y)) {
                moved = false; // разрыв — начинаем новый подпуть
                prevSx = Double.NaN;
                continue;
            }

            double sx = m2sx(x);
            double sy = m2sy(y);

            // Если точка слишком далеко за экраном — клиппируем по оси Y,
            // но не пропускаем: интерполируем пересечение с границей.
            if (sy < syMin || sy > syMax) {
                // Если предыдущая точка была в зоне — рисуем отрезок до границы
                if (moved && Double.isFinite(prevSy)) {
                    double clip = sy < syMin ? syMin : syMax;
                    double t = (clip - prevSy) / (sy - prevSy);
                    double clipSx = prevSx + t * (sx - prevSx);
                    path.lineTo(clipSx, clip);
                }
                moved = false;
                prevSx = sx; prevSy = sy;
                continue;
            }

            // Точка в допустимой зоне
            if (!moved) {
                // Если предыдущая точка была за границей — начинаем с пересечения
                if (Double.isFinite(prevSy) && (prevSy < syMin || prevSy > syMax)) {
                    double clip = prevSy < syMin ? syMin : syMax;
                    double t = (clip - prevSy) / (sy - prevSy);
                    double clipSx = prevSx + t * (sx - prevSx);
                    path.moveTo(clipSx, clip);
                    path.lineTo(sx, sy);
                } else {
                    path.moveTo(sx, sy);
                }
                moved = true;
            } else {
                path.lineTo(sx, sy);
            }
            prevSx = sx; prevSy = sy;
        }

        g2.draw(path);
    }

    private void drawRungeNotice(Graphics2D g2) {
        int W = getWidth(), H = getHeight();
        String line1 = "Zadané body majú veľký rozsah hodnôt —";
        String line2 = "graf sa môže zobrazovať nekorektne.";
        String line3 = "Zvážte Čebyševove uzly alebo znížte počet bodov.";

        Font f = ThemeManager.getRegularFont().deriveFont(Font.BOLD, (float) (ThemeManager.getBaseFontSize() - 1));
        g2.setFont(f);
        FontMetrics fm = g2.getFontMetrics(f);

        int boxW = Math.max(fm.stringWidth(line3) + 28, 400);
        int boxH = fm.getHeight() * 3 + 28;
        int bx = (W - boxW) / 2;
        int by = H - boxH - 14;

        g2.setColor(new Color(0, 0, 0, 170));
        g2.fillRoundRect(bx, by, boxW, boxH, 12, 12);
        g2.setColor(ThemeManager.getAccentColor());
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(bx, by, boxW, boxH, 12, 12);

        int lh = fm.getHeight(), tx = bx + 14, ty = by + fm.getAscent() + 10;
        g2.setColor(new Color(255, 200, 60)); g2.drawString("⚠  " + line1, tx, ty);
        g2.setColor(Color.WHITE);             g2.drawString(line2, tx, ty + lh);
        g2.setColor(ThemeManager.getAccentColor()); g2.drawString(line3, tx, ty + lh * 2);
    }

    private void drawGrid(Graphics2D g2) {
        DecimalFormat df = new DecimalFormat("0.##");
        Font gridFont = ThemeManager.getRegularFont().deriveFont(Font.PLAIN, 11f);
        g2.setFont(gridFont);
        FontMetrics fm = g2.getFontMetrics(gridFont);

        int W = getWidth(), H = getHeight();

        double stepX = niceStep(viewMaxX - viewMinX);
        for (double x = Math.ceil(viewMinX / stepX) * stepX; x <= viewMaxX + stepX * 0.01; x += stepX) {
            int px = (int) m2sx(x);
            g2.setColor(ThemeManager.getGridColor());
            g2.drawLine(px, 0, px, H);
            String lbl = df.format(x);
            int lblW = fm.stringWidth(lbl);
            int labelY = clamp((int) m2sy(0), fm.getHeight() + 2, H - 4);
            if (px > lblW + 2 && px < W - 12) {
                g2.setColor(ThemeManager.getTextColor());
                g2.drawString(lbl, px - lblW / 2, labelY - 3);
            }
        }

        double stepY = niceStep(viewMaxY - viewMinY);
        for (double y = Math.ceil(viewMinY / stepY) * stepY; y <= viewMaxY + stepY * 0.01; y += stepY) {
            int py = (int) m2sy(y);
            g2.setColor(ThemeManager.getGridColor());
            g2.drawLine(0, py, W, py);
            String lbl = df.format(y);
            int lblW = fm.stringWidth(lbl);
            int labelX = clamp((int) m2sx(0), 2, W - lblW - 4);
            if (py > 20 && py < H - 4) {
                g2.setColor(ThemeManager.getTextColor());
                g2.drawString(lbl, labelX + 3, py - 3);
            }
        }

        g2.setColor(ThemeManager.getAxisColor());
        g2.setStroke(new BasicStroke(1.5f));
        int ay = clamp((int) m2sy(0), 0, H);
        g2.drawLine(0, ay, W, ay);
        int ax = clamp((int) m2sx(0), 0, W);
        g2.drawLine(ax, 0, ax, H);
    }

    private int    clamp(int    v, int    lo, int    hi) { return Math.max(lo, Math.min(hi, v)); }

    private void drawPoints(Graphics2D g2) {
        int W = getWidth(), H = getHeight();

        Font lblFont = ThemeManager.getRegularFont().deriveFont(Font.PLAIN, ThemeManager.getBaseFontSize() - 2f);
        Font idxFont = lblFont.deriveFont(lblFont.getSize2D() * 0.72f);
        FontMetrics fm  = g2.getFontMetrics(lblFont);
        FontMetrics fmi = g2.getFontMetrics(idxFont);

        for (int idx = 0; idx < points.size(); idx++) {
            Point2D.Double pt = points.get(idx);
            double pxRaw = m2sx(pt.x);
            double pyRaw = m2sy(pt.y);

            int px = clamp((int) pxRaw, -15, W + 15);
            int py = clamp((int) pyRaw, -15, H + 15);

            int pointSize = computePointSize();
            int r = pointSize / 2;

            g2.setColor(Color.WHITE);
            g2.fillOval(px - r - 2, py - r - 2, pointSize + 4, pointSize + 4);
            g2.setColor(ThemeManager.getPointColor());
            g2.fillOval(px - r, py - r, pointSize, pointSize);
            g2.setStroke(new BasicStroke(2.0f));
            g2.setColor(new Color(255, 255, 255, 180));
            g2.drawOval(px - r - 1, py - r - 1, pointSize + 2, pointSize + 2);

            if (pxRaw >= -50 && pxRaw <= W + 50 && pyRaw >= -50 && pyRaw <= H + 50) {
                drawPointLabel(g2, idx, px, py, W, H, fm, fmi, lblFont, idxFont);
            }
        }
    }

    private int computePointSize() {
        if (points.isEmpty()) return 8;
        double ptMinY = points.getFirst().y, ptMaxY = ptMinY;
        for (Point2D.Double p : points) { ptMinY = Math.min(ptMinY, p.y); ptMaxY = Math.max(ptMaxY, p.y); }
        double ySpan = Math.abs(ptMaxY - ptMinY);
        if (ySpan > 1e7) return 16;
        if (ySpan > 1e5) return 12;
        return 8;
    }

    private void drawPointLabel(Graphics2D g2, int idx, int px, int py,
                                int W, int H,
                                FontMetrics fm, FontMetrics fmi,
                                Font lblFont, Font idxFont) {
        String pStr = "P";
        String iStr = String.valueOf(idx + 1);
        int pW   = fm.stringWidth(pStr);
        int iW   = fmi.stringWidth(iStr);
        int lblW = pW + iW + 2;
        int lblH = fm.getHeight();

        int[] offX = { 8,  8, -lblW - 4, -lblW - 4};
        int[] offY = {-8, lblH + 6, -8,  lblH + 6};
        int lx = px + 8, ly = py - 8;
        for (int o = 0; o < offX.length; o++) {
            int cx = px + offX[o];
            int cy = py + offY[o];
            if (cx >= 2 && cx + lblW <= W - 2 && cy - fm.getAscent() >= 2 && cy <= H - 2) {
                lx = cx; ly = cy; break;
            }
        }

        g2.setColor(new Color(0, 0, 0, 130));
        g2.fillRoundRect(lx - 2, ly - fm.getAscent() - 1, lblW + 4, lblH + 2, 4, 4);
        g2.setFont(lblFont);
        g2.setColor(ThemeManager.getTextColor());
        g2.drawString(pStr, lx, ly);
        g2.setFont(idxFont);
        g2.setColor(ThemeManager.getAccentColor());
        g2.drawString(iStr, lx + pW + 1, ly + fmi.getAscent() / 3);
    }

    private double niceStep(double r) {
        if (r <= 0 || !Double.isFinite(r)) return 1;
        double s = r / 8;
        double m = Math.pow(10, Math.floor(Math.log10(s)));
        double n = s / m;
        if      (n < 1.5) n = 1;
        else if (n < 3.5) n = 2;
        else if (n < 7.5) n = 5;
        else              n = 10;
        return n * m;
    }

    public void applyTheme() { setBackground(ThemeManager.getGraphBackground()); repaint(); }
    public void clearData()  { points.clear(); baryW = null; rungeWarning = false; repaint(); }
}