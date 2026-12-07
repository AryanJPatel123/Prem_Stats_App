package pl.ui.charts;

import pl.ui.Theme;

import javax.swing.JComponent;
import javax.swing.ToolTipManager;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleFunction;

/**
 * Horizontal ranked bar chart. Bars are neutral; one bar (the leader by default) carries the accent,
 * so the eye lands on what matters. Rows are a fixed 28px, so a short list stays compact.
 */
public class BarChart extends JComponent {
    private static final int PAD = 20, ROW = 28, BAR = 12, TITLE_H = 44;

    private String title = "";
    private String caption = "";
    private List<String> labels = List.of();
    private double[] values = new double[0];
    private Color accent = Theme.ACCENT;
    private int highlight = 0;
    private DoubleFunction<String> format = v -> String.format("%.0f", v);
    private final List<Rectangle> hitAreas = new ArrayList<>();
    private int hover = -1;

    public BarChart() {
        setOpaque(true);
        setBackground(Theme.SURFACE);
        ToolTipManager.sharedInstance().registerComponent(this);
        MouseAdapter m = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) { setHover(indexAt(e.getX(), e.getY())); }
            @Override public void mouseExited(MouseEvent e) { setHover(-1); }
        };
        addMouseListener(m);
        addMouseMotionListener(m);
    }

    /** @param accent colour of the highlighted bar (index 0 unless {@link #setHighlight} says otherwise) */
    public void setData(String title, List<String> labels, double[] values, Color accent, DoubleFunction<String> format) {
        this.title = title;
        this.labels = labels;
        this.values = values;
        this.accent = accent;
        this.format = format;
        this.hover = -1;
        this.highlight = 0;
        revalidate();
        repaint();
    }

    public void setHighlight(int index) { highlight = index; repaint(); }
    private String emptyText = "No data for this selection";
    public void setEmptyText(String text) { emptyText = text; repaint(); }
    public void setCaption(String caption) { this.caption = caption == null ? "" : caption; repaint(); }

    private void setHover(int i) { if (i != hover) { hover = i; repaint(); } }

    private int indexAt(int x, int y) {
        for (int i = 0; i < hitAreas.size(); i++) if (hitAreas.get(i).contains(x, y)) return i;
        return -1;
    }

    @Override public String getToolTipText(MouseEvent e) {
        int i = indexAt(e.getX(), e.getY());
        return i < 0 ? null : "<html>" + labels.get(i) + "<br>" + title + ": " + format.apply(values[i]) + "</html>";
    }

    @Override public Dimension getPreferredSize() {
        return new Dimension(480, TITLE_H + labels.size() * ROW + 28 + PAD);
    }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.antialias(g);
        g.setColor(getBackground());
        g.fillRect(0, 0, getWidth(), getHeight());
        hitAreas.clear();

        g.setFont(Theme.H2);
        g.setColor(Theme.TEXT);
        g.drawString(title, PAD, PAD + 12);
        if (!caption.isEmpty()) {
            g.setFont(Theme.SMALL);
            g.setColor(Theme.TEXT_MUTED);
            FontMetrics cm = g.getFontMetrics();
            g.drawString(caption, getWidth() - PAD - cm.stringWidth(caption), PAD + 12);
        }
        if (labels.isEmpty()) {
            g.setFont(Theme.BASE);
            g.setColor(Theme.TEXT_MUTED);
            g.drawString(emptyText, PAD, TITLE_H + 20);
            g.dispose();
            return;
        }

        g.setFont(Theme.BASE);
        FontMetrics fm = g.getFontMetrics();
        int labelW = 0;
        for (String l : labels) labelW = Math.max(labelW, fm.stringWidth(l));
        g.setFont(Theme.MONO_SMALL);
        FontMetrics mm = g.getFontMetrics();
        int valueW = 0;
        for (double v : values) valueW = Math.max(valueW, mm.stringWidth(format.apply(v)));

        int top = TITLE_H;
        int left = PAD + labelW + Theme.S3, right = getWidth() - PAD - valueW - Theme.S2;
        double min = 0, max = 0;
        for (double v : values) { min = Math.min(min, v); max = Math.max(max, v); }
        if (max == min) max = min + 1;
        double scale = (right - left) / (max - min);
        int zeroX = (int) Math.round(left + (0 - min) * scale);
        int bottom = top + ROW * labels.size();

        // Quiet grid at "nice" ticks, mono tick labels underneath.
        double step = niceStep((max - min) / 5);
        for (double t = Math.ceil(min / step) * step; t <= max + 1e-9; t += step) {
            int x = (int) Math.round(left + (t - min) * scale);
            g.setColor(Theme.GRID);
            g.fillRect(x, top, 1, bottom - top);
            g.setColor(Theme.TEXT_MUTED);
            String s = format.apply(t);
            g.drawString(s, x - mm.stringWidth(s) / 2, bottom + 18);
        }

        for (int i = 0; i < labels.size(); i++) {
            int y = top + i * ROW;
            double v = values[i];
            int x1 = (int) Math.round(left + (Math.min(0, v) - min) * scale);
            int x2 = (int) Math.round(left + (Math.max(0, v) - min) * scale);
            boolean lead = i == highlight;
            Color fill = lead ? accent : i == hover ? new Color(0xa3a3a3) : Theme.NEUTRAL;
            g.setColor(fill);
            int by = y + (ROW - BAR) / 2;
            int w = Math.max(2, x2 - x1);
            g.fillRoundRect(x1, by, w, BAR, 4, 4);
            // Square at the baseline, rounded at the data end.
            if (v >= 0) g.fillRect(x1, by, Math.min(4, w), BAR);
            else g.fillRect(x2 - Math.min(4, w), by, Math.min(4, w), BAR);

            int textY = y + (ROW - fm.getHeight()) / 2 + fm.getAscent();
            g.setFont(Theme.BASE);
            g.setColor(lead || i == hover ? Theme.TEXT : Theme.TEXT_SECONDARY);
            g.drawString(labels.get(i), left - Theme.S3 - fm.stringWidth(labels.get(i)), textY);
            g.setFont(Theme.MONO_SMALL);
            g.setColor(lead ? Theme.TEXT : Theme.TEXT_MUTED);
            String vs = format.apply(v);
            if (v >= 0) g.drawString(vs, x2 + Theme.S2, textY);
            else g.drawString(vs, x1 - Theme.S2 - mm.stringWidth(vs), textY);

            hitAreas.add(new Rectangle(0, y, getWidth(), ROW));
        }
        g.setColor(Theme.BORDER);
        g.fillRect(zeroX, top, 1, bottom - top);
        g.dispose();
    }

    static double niceStep(double raw) {
        if (raw <= 0) return 1;
        double mag = Math.pow(10, Math.floor(Math.log10(raw)));
        double n = raw / mag;
        return (n < 1.5 ? 1 : n < 3 ? 2 : n < 7 ? 5 : 10) * mag;
    }
}
