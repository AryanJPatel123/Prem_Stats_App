package pl.ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.util.Set;

/**
 * Design tokens and shared building blocks.
 *
 * Direction: exact, matchday, a little nerdy. Surfaces are a plain graphite ramp so the data carries
 * the colour; Premier League purple is the one accent (primary action, selection, the figure that
 * matters, the scoreline heatmap). Signature: the broadcast "scorebug", club codes with mono figures,
 * e.g. FUL 0.96 – 1.49 BRE, used wherever a score or an expected-goals pair is shown.
 */
public final class Theme {
    private Theme() { }

    // ---------------------------------------------------------------- spacing (4px grid)
    public static final int S1 = 4, S2 = 8, S3 = 12, S4 = 16, S5 = 20, S6 = 24, S8 = 32;
    /** Height of every control: buttons, combo boxes, spinners, text fields. */
    public static final int CONTROL_H = 32;
    public static final int ROW_H = 32;
    public static final int RADIUS_CONTROL = 8, RADIUS_CARD = 12;

    // ---------------------------------------------------------------- neutrals (graphite, light)
    public static final Color PAGE = new Color(0xfafafa);
    public static final Color SURFACE = Color.WHITE;
    public static final Color RAISED = new Color(0xf4f4f5);
    public static final Color TEXT = new Color(0x171717);
    public static final Color TEXT_SECONDARY = new Color(0x525252);
    public static final Color TEXT_MUTED = new Color(0x737373);
    /** Card and table hairlines: primary text at about 8%. */
    public static final Color HAIRLINE = new Color(0xebebeb);
    /** Control outlines, a step stronger than a hairline so inputs read as inputs. */
    public static final Color BORDER = new Color(0xdcdcdc);
    public static final Color GRID = new Color(0xf0f0f0);
    public static final Color TRACK = new Color(0xededed);
    public static final Color HOVER = RAISED;
    public static final Color NEUTRAL = new Color(0xd4d4d4);
    public static final Color NEUTRAL_DARK = new Color(0x3f3f46);

    // ---------------------------------------------------------------- accent
    public static final Color ACCENT = new Color(0x37003c);          // Premier League purple
    public static final Color ACCENT_HOVER = new Color(0x4b1251);
    public static final Color ACCENT_SOFT = new Color(0xb8a2bb);     // focus rings, secondary zone marker
    public static final Color SELECTION = new Color(0xeee8ef);       // accent at ~8% on white
    public static final Color PRIMARY = ACCENT;

    // ---------------------------------------------------------------- meaning
    public static final Color GOOD = new Color(0x16a34a);
    public static final Color BAD = new Color(0xdc2626);
    public static final Color ZONE_UCL = ACCENT;
    public static final Color ZONE_EUROPE = ACCENT_SOFT;
    public static final Color ZONE_RELEGATION = BAD;

    /** Categorical colours for the points race only, where lines must be told apart. Purple leads. */
    public static final Color[] SERIES = {
            ACCENT, new Color(0x3b6fd4), new Color(0xe0703a), new Color(0x14958f),
            new Color(0xc79a1e), new Color(0xcf5f96), new Color(0x4d8f3f), new Color(0x7c8594)
    };

    /** Stops of the purple scoreline ramp, light to dark. */
    private static final Color[] RAMP = {
            new Color(0xf8f4f9), new Color(0xe6d6e9), new Color(0xcaaad0), new Color(0x9e6fa7),
            new Color(0x6c3475), new Color(0x37003c)
    };

    // ---------------------------------------------------------------- type
    // Segoe UI regular and Semibold only: hierarchy comes from size and colour, never 700 weights.
    // Whole-point sizes only: fractional sizes make Segoe UI mis-space letters.
    public static final Font BASE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font SMALL = BASE.deriveFont(12f);
    public static final Font SEMIBOLD = semibold(13);
    public static final Font BOLD = SEMIBOLD;
    public static final Font H2 = semibold(15);
    public static final Font TITLE = semibold(18);
    public static final Font FIGURE = BASE.deriveFont(24f);
    public static final Font HERO = BASE.deriveFont(28f);
    public static final Font MONO = mono(13);
    public static final Font MONO_SMALL = mono(12);

    private static Font semibold(int size) {
        Font f = new Font("Segoe UI Semibold", Font.PLAIN, size);
        return f.getFamily().equals(Font.DIALOG) ? BASE.deriveFont(Font.BOLD, (float) size) : f;
    }

    private static Font mono(int size) {
        Set<String> installed = Set.of(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String name : new String[]{"Cascadia Mono", "Consolas"}) {
            if (installed.contains(name)) return new Font(name, Font.PLAIN, size);
        }
        return new Font(Font.MONOSPACED, Font.PLAIN, size);
    }

    // ---------------------------------------------------------------- helpers

    public static Border padding(int px) { return BorderFactory.createEmptyBorder(px, px, px, px); }

    /** Standard screen: 24px page padding, header / content / footnote separated by 16. */
    public static void page(JPanel p) {
        p.setLayout(new BorderLayout(0, S4));
        p.setBackground(PAGE);
        p.setBorder(padding(S6));
    }

    public static void antialias(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    /** A muted explanatory note under a screen; wraps to the available width. */
    public static JLabel note(String text) {
        return label("<html>" + text + "</html>", SMALL, TEXT_MUTED);
    }

    /** Readable text colour on top of a filled background. */
    public static Color inkOn(Color bg) {
        double lum = (0.299 * bg.getRed() + 0.587 * bg.getGreen() + 0.114 * bg.getBlue()) / 255;
        return lum > 0.62 ? TEXT : Color.WHITE;
    }

    public static Color mix(Color a, Color b, double t) {
        return new Color(
                (int) Math.round(a.getRed() * (1 - t) + b.getRed() * t),
                (int) Math.round(a.getGreen() * (1 - t) + b.getGreen() * t),
                (int) Math.round(a.getBlue() * (1 - t) + b.getBlue() * t));
    }

    /** Purple ramp for the scoreline heatmap, t in [0, 1]. */
    public static Color sequential(double t) {
        t = Math.max(0, Math.min(1, t)) * (RAMP.length - 1);
        int i = Math.min(RAMP.length - 2, (int) Math.floor(t));
        return mix(RAMP[i], RAMP[i + 1], t - i);
    }

    public static String pct(double p) {
        if (p <= 0) return "-";
        if (p < 0.001) return "<0.1%";
        if (p > 0.999 && p < 1) return ">99.9%";
        return String.format("%.1f%%", p * 100);
    }

    /** The scorebug: "FUL 0.96 – 1.49 BRE". */
    public static String scorebug(String home, String left, String right, String away) {
        return home + "  " + left + " – " + right + "  " + away;
    }

    public static String ordinal(int n) {
        String suf = (n % 100 >= 11 && n % 100 <= 13) ? "th" : switch (n % 10) {
            case 1 -> "st"; case 2 -> "nd"; case 3 -> "rd"; default -> "th";
        };
        return n + suf;
    }

    // ---------------------------------------------------------------- cards

    /**
     * White card with a rounded hairline. The outline is drawn after the children, so tables and
     * charts placed edge to edge inside still get a clean rounded frame.
     */
    public static class Card extends JPanel {
        private final int arc;

        public Card(LayoutManager layout) { this(layout, S5); }

        public Card(LayoutManager layout, int pad) {
            super(layout);
            this.arc = RADIUS_CARD;
            setOpaque(false);
            setBorder(padding(pad));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            antialias(g2);
            g2.setColor(SURFACE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            g2.dispose();
        }

        @Override public void paint(Graphics g) {
            super.paint(g);
            Graphics2D g2 = (Graphics2D) g.create();
            antialias(g2);
            g2.setColor(HAIRLINE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            g2.dispose();
        }
    }

    /** Wraps a table or chart edge to edge in a card (1px inset for the outline). */
    public static Card framed(Component c) {
        Card card = new Card(new BorderLayout(), 1);
        card.add(c, BorderLayout.CENTER);
        return card;
    }

    /** Card with a title row (15 semibold, optional muted caption on the right) above its body. */
    public static Card titled(String title, JComponent caption, Component body) {
        Card card = new Card(new BorderLayout(0, S3));
        JPanel head = new JPanel(new BorderLayout(S3, 0));
        head.setOpaque(false);
        head.add(label(title, H2, TEXT), BorderLayout.WEST);
        if (caption != null) head.add(caption, BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    // ---------------------------------------------------------------- toolbar

    /**
     * The header row every screen starts with: title, then labelled filters with fixed 8 / 16 gaps,
     * and an optional right-hand side for meta text or a secondary action. 32px tall.
     */
    public static final class Toolbar extends JPanel {
        private final JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        private final JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));

        public Toolbar() {
            super(new BorderLayout(S4, 0));
            setOpaque(false);
            left.setOpaque(false);
            right.setOpaque(false);
            add(left, BorderLayout.CENTER);
            add(right, BorderLayout.EAST);
        }

        public Toolbar title(String text) {
            left.add(label(text, TITLE, TEXT));
            left.add(Box.createHorizontalStrut(S6));
            return this;
        }

        public Toolbar field(String text, Component control) {
            left.add(label(text, SMALL, TEXT_SECONDARY));
            left.add(Box.createHorizontalStrut(S2));
            left.add(control);
            left.add(Box.createHorizontalStrut(S4));
            return this;
        }

        public Toolbar add(Component c, int gapAfter) {
            left.add(c);
            if (gapAfter > 0) left.add(Box.createHorizontalStrut(gapAfter));
            return this;
        }

        public Toolbar right(Component c) {
            if (right.getComponentCount() > 0) right.add(Box.createHorizontalStrut(S3));
            right.add(c);
            return this;
        }

        @Override public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width, Math.max(d.height, CONTROL_H));
        }
    }

    // ---------------------------------------------------------------- tables

    public static void styleTable(JTable table) {
        table.setFont(BASE);
        table.setRowHeight(ROW_H);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(false);
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.setBackground(SURFACE);
        table.setAutoCreateRowSorter(false);
        table.setDefaultRenderer(Object.class, new StripedRenderer());
        table.setDefaultRenderer(String.class, new StripedRenderer());
        table.setDefaultRenderer(Integer.class, new NumberRenderer("%d"));
        table.setDefaultRenderer(Double.class, new NumberRenderer("%.2f"));

        JTableHeader header = table.getTableHeader();
        header.setFont(SEMIBOLD.deriveFont(12f));
        header.setBackground(SURFACE);
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new HeaderRenderer());
        header.setPreferredSize(new Dimension(0, ROW_H));
    }

    /** Plain cell: hairline under each row, accent-tinted selection, focus outline on the lead cell. */
    public static class StripedRenderer extends DefaultTableCellRenderer {
        private Color ink = TEXT;
        private Font font = BASE;
        private boolean focused;

        public StripedRenderer secondary() { ink = TEXT_SECONDARY; return this; }
        public StripedRenderer strong() { font = SEMIBOLD; return this; }
        public StripedRenderer mono() { font = MONO; return this; }
        public StripedRenderer align(int a) { setHorizontalAlignment(a); return this; }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, false, row, col);
            focused = focus && t.isFocusOwner();
            setBorder(BorderFactory.createEmptyBorder(0, S3, 0, S3));
            if (!sel) setBackground(SURFACE);
            setForeground(sel ? TEXT : ink);
            setFont(font);
            return this;
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.setColor(GRID);
            g.fillRect(0, getHeight() - 1, getWidth(), 1);
            if (focused) {
                g.setColor(ACCENT_SOFT);
                g.drawRect(0, 0, getWidth() - 1, getHeight() - 2);
            }
        }
    }

    public static class NumberRenderer extends StripedRenderer {
        private final String format;
        public NumberRenderer(String format) { this.format = format; setHorizontalAlignment(SwingConstants.RIGHT); }
        @Override protected void setValue(Object v) {
            setText(v == null ? "" : v instanceof Number n && format.contains("d") ? String.format(format, n.intValue())
                    : v instanceof Number n ? String.format(format, n.doubleValue()) : v.toString());
        }
    }

    public static class PercentRenderer extends StripedRenderer {
        public PercentRenderer() { setHorizontalAlignment(SwingConstants.RIGHT); }
        @Override protected void setValue(Object v) { setText(v instanceof Double d ? pct(d) : ""); }
    }

    /** W/D/L form as small tinted squares that keep their letter. */
    public static class FormRenderer extends StripedRenderer {
        private static final Color W_BG = new Color(0xdcfce7), W_INK = new Color(0x15803d);
        private static final Color D_BG = new Color(0xf1f1f2), D_INK = new Color(0x52525b);
        private static final Color L_BG = new Color(0xfee2e2), L_INK = new Color(0xb91c1c);
        private String form = "";

        @Override protected void setValue(Object v) { form = v == null ? "" : v.toString(); setText(""); }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            antialias(g);
            int size = 20, gap = 4, x = S3, y = (getHeight() - size) / 2;
            g.setFont(SEMIBOLD.deriveFont(11f));
            FontMetrics fm = g.getFontMetrics();
            for (char c : form.toCharArray()) {
                g.setColor(c == 'W' ? W_BG : c == 'L' ? L_BG : D_BG);
                g.fillRoundRect(x, y, size, size, 8, 8);
                g.setColor(c == 'W' ? W_INK : c == 'L' ? L_INK : D_INK);
                String s = String.valueOf(c);
                g.drawString(s, x + (size - fm.stringWidth(s)) / 2, y + (size - fm.getHeight()) / 2 + fm.getAscent());
                x += size + gap;
            }
        }
    }

    /** Column header: muted label aligned like its data, hairline under it, accent marker on the sorted column. */
    private static class HeaderRenderer extends DefaultTableCellRenderer {
        private final Border border = BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, HAIRLINE), BorderFactory.createEmptyBorder(0, S3, 0, S3));
        private SortOrder order;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, false, false, row, col);
            setFont(SEMIBOLD.deriveFont(12f));
            setForeground(TEXT_MUTED);
            setBackground(SURFACE);
            setBorder(border);

            TableCellRenderer cell = t.getColumnModel().getColumn(col).getCellRenderer();
            if (cell == null) cell = t.getDefaultRenderer(t.getColumnClass(col));
            int align = cell instanceof JLabel jl ? jl.getHorizontalAlignment() : LEFT;
            if (align == LEADING) align = LEFT;
            setHorizontalAlignment(align);

            order = null;
            RowSorter<?> sorter = t.getRowSorter();
            if (sorter != null) {
                for (RowSorter.SortKey key : sorter.getSortKeys()) {
                    if (key.getColumn() == t.convertColumnIndexToModel(col)) { order = key.getSortOrder(); break; }
                }
            }
            if (order == SortOrder.ASCENDING || order == SortOrder.DESCENDING) setForeground(TEXT);
            else order = null;
            setToolTipText("Sort by " + v);
            return this;
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (order == null) return;
            Graphics2D g2 = (Graphics2D) g.create();
            antialias(g2);
            g2.setColor(ACCENT);
            g2.fillRect(0, getHeight() - 2, getWidth(), 2);
            int cx = getWidth() / 2, y = 4;
            boolean up = order == SortOrder.ASCENDING;
            g2.fillPolygon(new int[]{cx - 4, cx + 4, cx}, up ? new int[]{y + 4, y + 4, y} : new int[]{y, y, y + 4}, 3);
            g2.dispose();
        }
    }
}
