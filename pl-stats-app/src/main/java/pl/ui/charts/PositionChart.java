package pl.ui.charts;

import pl.ui.Theme;

import javax.swing.JComponent;
import javax.swing.ToolTipManager;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;

/**
 * One club's chance of finishing in each position, 1st to 20th, as columns. The most likely position
 * carries the accent; a thin zone strip under the axis marks Champions League, Europe and relegation.
 */
public class PositionChart extends JComponent {
    private static final int PAD_X = 4, AXIS_H = 36, LABEL_H = 20;
    private double[] probs = new double[0];
    private int left, colW;

    public PositionChart() {
        setOpaque(false);
        ToolTipManager.sharedInstance().registerComponent(this);
    }

    public void setData(double[] positionProbs) {
        this.probs = positionProbs;
        repaint();
    }

    @Override public Dimension getPreferredSize() { return new Dimension(480, 200); }

    @Override public String getToolTipText(MouseEvent e) {
        if (colW == 0) return null;
        int i = (e.getX() - left) / colW;
        return i < 0 || i >= probs.length ? null : Theme.ordinal(i + 1) + ": " + Theme.pct(probs[i]);
    }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.antialias(g);
        int n = probs.length;
        if (n == 0) { g.dispose(); return; }

        double max = 0;
        int best = 0;
        for (int i = 0; i < n; i++) if (probs[i] > max) { max = probs[i]; best = i; }
        if (max == 0) max = 1;

        left = PAD_X;
        colW = (getWidth() - 2 * PAD_X) / n;
        int base = getHeight() - AXIS_H;
        int plotTop = LABEL_H;
        int barW = Math.max(4, colW - 6);

        g.setColor(Theme.HAIRLINE);
        g.fillRect(left, base, colW * n, 1);

        g.setFont(Theme.MONO_SMALL);
        FontMetrics mm = g.getFontMetrics();
        for (int i = 0; i < n; i++) {
            int x = left + i * colW + (colW - barW) / 2;
            int h = (int) Math.round((base - plotTop) * probs[i] / max);
            g.setColor(i == best ? Theme.ACCENT : Theme.NEUTRAL);
            if (h > 0) {
                g.fillRoundRect(x, base - h, barW, h + 3, 4, 4);
                g.setColor(Theme.SURFACE);
                g.fillRect(x, base, barW, 3);
            }
            if (probs[i] >= 0.005) {
                String s = String.format("%.0f", probs[i] * 100);
                g.setColor(i == best ? Theme.TEXT : Theme.TEXT_MUTED);
                g.drawString(s, left + i * colW + (colW - mm.stringWidth(s)) / 2, base - h - 6);
            }
            String pos = String.valueOf(i + 1);
            g.setColor(i == best ? Theme.TEXT : Theme.TEXT_MUTED);
            g.drawString(pos, left + i * colW + (colW - mm.stringWidth(pos)) / 2, base + 16);
        }

        // Zone strip under the axis.
        int zy = base + 24;
        zone(g, 0, 4, Theme.ZONE_UCL, zy, n);
        zone(g, 4, 7, Theme.ZONE_EUROPE, zy, n);
        zone(g, n - 3, n, Theme.ZONE_RELEGATION, zy, n);
        g.dispose();
    }

    private void zone(Graphics2D g, int from, int to, Color c, int y, int n) {
        if (from < 0 || to > n) return;
        g.setColor(c);
        g.fillRect(left + from * colW + 2, y, (to - from) * colW - 4, 3);
    }
}
