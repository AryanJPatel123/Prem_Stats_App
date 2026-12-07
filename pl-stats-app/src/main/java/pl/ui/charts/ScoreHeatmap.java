package pl.ui.charts;

import pl.ui.Theme;

import javax.swing.JComponent;
import javax.swing.ToolTipManager;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;

/**
 * Scoreline probabilities: rows are home goals, columns away goals, shaded on the purple ramp.
 * The most likely score gets a dark outline. Sits inside a card that supplies the title.
 */
public class ScoreHeatmap extends JComponent {
    private static final int SHOW = 6; // 0..5 goals each side
    private static final int AXIS = 44, GAP = 2; // room for the club code and the goal numbers
    private double[][] matrix;
    private String homeName = "Home", awayName = "Away";
    private int originX, originY, cell;

    public ScoreHeatmap() {
        setOpaque(false);
        ToolTipManager.sharedInstance().registerComponent(this);
    }

    public void setData(double[][] matrix, String homeName, String awayName) {
        this.matrix = matrix;
        this.homeName = homeName;
        this.awayName = awayName;
        repaint();
    }

    @Override public Dimension getPreferredSize() { return new Dimension(AXIS + SHOW * 48, AXIS + SHOW * 44); }

    @Override public String getToolTipText(MouseEvent e) {
        if (matrix == null || cell == 0) return null;
        int a = (e.getX() - originX) / cell, h = (e.getY() - originY) / cell;
        if (e.getX() < originX || e.getY() < originY || a >= SHOW || h >= SHOW) return null;
        return Theme.scorebug(homeName, String.valueOf(h), String.valueOf(a), awayName) + "   " + Theme.pct(matrix[h][a]);
    }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.antialias(g);
        if (matrix == null) { g.dispose(); return; }

        double max = 0;
        int bestH = 0, bestA = 0;
        for (int h = 0; h < SHOW; h++)
            for (int a = 0; a < SHOW; a++)
                if (matrix[h][a] > max) { max = matrix[h][a]; bestH = h; bestA = a; }

        cell = Math.max(28, Math.min((getWidth() - AXIS) / SHOW, (getHeight() - AXIS) / SHOW));
        originX = AXIS;
        originY = AXIS;

        // Axis: away goals across the top, home goals down the side, in mono.
        g.setFont(Theme.MONO_SMALL);
        FontMetrics mm = g.getFontMetrics();
        g.setColor(Theme.TEXT_MUTED);
        for (int i = 0; i < SHOW; i++) {
            String s = String.valueOf(i);
            g.drawString(s, originX + i * cell + (cell - mm.stringWidth(s)) / 2, originY - 10);
            g.drawString(s, originX - 12 - mm.stringWidth(s) / 2, originY + i * cell + (cell + mm.getAscent()) / 2 - 2);
        }
        // Club codes centred on their axis: away above the columns, home turned up the side.
        g.setColor(Theme.TEXT_SECONDARY);
        String away = awayName + " goals", home = homeName + " goals";
        g.drawString(away, originX + (SHOW * cell - mm.stringWidth(away)) / 2, mm.getAscent());
        Graphics2D r = (Graphics2D) g.create();
        r.rotate(-Math.PI / 2);
        r.drawString(home, -(originY + (SHOW * cell + mm.stringWidth(home)) / 2), mm.getAscent());
        r.dispose();

        g.setFont(cell >= 40 ? Theme.MONO_SMALL : Theme.MONO_SMALL.deriveFont(11f));
        FontMetrics fm = g.getFontMetrics();
        for (int h = 0; h < SHOW; h++) {
            for (int a = 0; a < SHOW; a++) {
                double p = matrix[h][a];
                Color c = Theme.sequential(max == 0 ? 0 : Math.sqrt(p / max));
                int x = originX + a * cell, y = originY + h * cell;
                g.setColor(c);
                g.fillRoundRect(x + GAP / 2, y + GAP / 2, cell - GAP, cell - GAP, 6, 6);
                String s = p < 0.0005 ? "" : String.format("%.1f", p * 100);
                g.setColor(Theme.inkOn(c));
                g.drawString(s, x + (cell - fm.stringWidth(s)) / 2, y + (cell - fm.getHeight()) / 2 + fm.getAscent());
            }
        }
        // Outline the most likely scoreline.
        g.setColor(Theme.TEXT);
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(originX + bestA * cell, originY + bestH * cell, cell - 1, cell - 1, 8, 8);
        g.dispose();
    }
}
