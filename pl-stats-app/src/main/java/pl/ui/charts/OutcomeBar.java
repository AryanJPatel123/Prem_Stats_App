package pl.ui.charts;

import pl.ui.Theme;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

/**
 * Home win / draw / away win: three figures over one 100% stacked bar. The figures are stated once,
 * above the bar; the bar only shows the proportions. Home carries the accent, the draw is neutral,
 * the away side a dark neutral.
 */
public class OutcomeBar extends JComponent {
    private static final Color HOME = Theme.ACCENT, DRAW = Theme.NEUTRAL, AWAY = Theme.NEUTRAL_DARK;
    private static final int BAR_H = 12;
    private double home, draw, away;
    private String homeName = "", awayName = "";

    public OutcomeBar() { setOpaque(false); }

    public void setData(String homeName, double home, double draw, double away, String awayName) {
        this.homeName = homeName;
        this.awayName = awayName;
        this.home = home;
        this.draw = draw;
        this.away = away;
        repaint();
    }

    @Override public Dimension getPreferredSize() { return new Dimension(600, 84); }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.antialias(g);
        double total = home + draw + away;
        if (total <= 0) { g.dispose(); return; }

        int w = getWidth();
        String[] names = {homeName + " win", "Draw", awayName + " win"};
        double[] vals = {home, draw, away};
        Color[] cols = {HOME, DRAW, AWAY};

        // Labels (12, secondary, with a key square) and figures (24, primary) at left, centre, right.
        for (int i = 0; i < 3; i++) {
            g.setFont(Theme.SMALL);
            FontMetrics lm = g.getFontMetrics();
            int labelW = 8 + Theme.S2 + lm.stringWidth(names[i]);
            g.setFont(Theme.FIGURE);
            FontMetrics fm = g.getFontMetrics();
            String fig = Theme.pct(vals[i]);
            int figW = fm.stringWidth(fig);
            int lx = i == 0 ? 0 : i == 2 ? w - labelW : (w - labelW) / 2;
            int fx = i == 0 ? 0 : i == 2 ? w - figW : (w - figW) / 2;

            g.setColor(cols[i]);
            g.fillRoundRect(lx, 4, 8, 8, 2, 2);
            g.setFont(Theme.SMALL);
            g.setColor(Theme.TEXT_SECONDARY);
            g.drawString(names[i], lx + 8 + Theme.S2, 13);
            g.setFont(Theme.FIGURE);
            g.setColor(Theme.TEXT);
            g.drawString(fig, fx, 20 + fm.getAscent());
        }

        int barY = getHeight() - BAR_H;
        int wH = (int) Math.round(w * home / total);
        int wD = (int) Math.round(w * draw / total);
        int wA = w - wH - wD;
        g.setColor(HOME);
        g.fillRoundRect(0, barY, wH + 8, BAR_H, 6, 6);
        g.setColor(AWAY);
        g.fillRoundRect(wH + wD - 8, barY, wA + 8, BAR_H, 6, 6);
        g.setColor(DRAW);
        g.fillRect(wH, barY, wD, BAR_H);
        // 2px gaps in the card colour between segments
        g.setColor(Theme.SURFACE);
        g.fillRect(wH - 1, barY, 2, BAR_H);
        g.fillRect(wH + wD - 1, barY, 2, BAR_H);
        g.dispose();
    }
}
