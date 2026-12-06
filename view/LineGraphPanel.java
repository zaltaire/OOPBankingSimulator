package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JPanel;

/**
 * Custom Swing panel that renders a 2D line graph with axes, grid lines,
 * min/max labels, and an antialiased polyline for historical financial data.
 */
public class LineGraphPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final String title;
    private final Color lineColor;
    private List<Double> data;

    /**
     * Constructs a {@code LineGraphPanel} with the given title and line color.
     *
     * @param title     the chart title
     * @param lineColor the color used to draw the data polyline
     */
    public LineGraphPanel(String title, Color lineColor) {
        this.title = title;
        this.lineColor = lineColor;
        this.data = new ArrayList<>();
        setBackground(Color.WHITE);
    }

    /**
     * Replaces the plotted data with a defensive copy and triggers a repaint.
     *
     * @param data list of historical values
     */
    public void setData(List<Double> data) {
        this.data = (data == null) ? new ArrayList<>() : new ArrayList<>(data);
        repaint();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int padLeft = 75;
            int padRight = 20;
            int padTop = 38;
            int padBottom = 30;

            int plotW = Math.max(1, width - padLeft - padRight);
            int plotH = Math.max(1, height - padTop - padBottom);

            // Title
            g2.setColor(new Color(30, 35, 45));
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
            FontMetrics fmTitle = g2.getFontMetrics();
            g2.drawString(title, (width - fmTitle.stringWidth(title)) / 2, 22);

            // Grid lines
            g2.setColor(new Color(230, 234, 240));
            int gridRows = 4;
            for (int i = 0; i <= gridRows; i++) {
                int y = padTop + (i * plotH) / gridRows;
                g2.drawLine(padLeft, y, padLeft + plotW, y);
            }

            // Axes
            g2.setColor(new Color(120, 130, 145));
            g2.drawLine(padLeft, padTop, padLeft, padTop + plotH);
            g2.drawLine(padLeft, padTop + plotH, padLeft + plotW, padTop + plotH);

            if (data.isEmpty()) {
                g2.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 12));
                g2.drawString("No data", padLeft + plotW / 2 - 24, padTop + plotH / 2);
                return;
            }

            double min = Double.POSITIVE_INFINITY;
            double max = Double.NEGATIVE_INFINITY;
            for (Double val : data) {
                if (val != null) {
                    min = Math.min(min, val);
                    max = Math.max(max, val);
                }
            }
            if (min == Double.POSITIVE_INFINITY) {
                return;
            }
            if (Double.compare(min, max) == 0) {
                min -= 1.0;
                max += 1.0;
            }
            double range = max - min;

            // Min / Max labels
            NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.US);
            nf.setMaximumFractionDigits(0);
            g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
            g2.setColor(new Color(80, 90, 105));
            g2.drawString(nf.format(max), 6, padTop + 10);
            g2.drawString(nf.format(min), 6, padTop + plotH);

            // Polyline
            g2.setColor(lineColor);
            g2.setStroke(new BasicStroke(2.2f));

            int n = data.size();
            if (n == 1) {
                int x = padLeft + plotW / 2;
                int y = padTop + plotH / 2;
                g2.fillOval(x - 4, y - 4, 8, 8);
                return;
            }

            int[] xs = new int[n];
            int[] ys = new int[n];
            for (int i = 0; i < n; i++) {
                xs[i] = padLeft + (int) Math.round((i * (double) plotW) / (n - 1));
                double normalized = (data.get(i) - min) / range;
                ys[i] = padTop + plotH - (int) Math.round(normalized * plotH);
            }
            g2.drawPolyline(xs, ys, n);
        } finally {
            g2.dispose();
        }
    }
}
