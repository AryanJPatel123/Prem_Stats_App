package pl.ui;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFormattedTextField;
import javax.swing.JProgressBar;
import javax.swing.JScrollBar;
import javax.swing.JSpinner;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.InsetsUIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicProgressBarUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicSpinnerUI;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;

/**
 * Flat, quiet controls on top of Metal: buttons, combo boxes, spinners, check boxes, scroll bars and
 * progress bars. Every control is 32px tall with an 8px radius. Install once before any UI is created.
 */
public final class Look {
    private Look() { }

    /** Client property on a JButton: "primary" (filled accent) or "nav" (top navigation item). */
    public static final String VARIANT = "pl.variant";
    /** Client property on a "nav" button: Boolean.TRUE when it is the current screen. */
    public static final String SELECTED = "pl.selected";

    public static void install() {
        System.setProperty("swing.boldMetal", "false");
        try {
            MetalLookAndFeel.setCurrentTheme(new DefaultMetalTheme());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception ignored) { }

        UIManager.put("ClassLoader", Look.class.getClassLoader());
        String pkg = Look.class.getName();
        UIManager.put("ButtonUI", pkg + "$ButtonUI");
        UIManager.put("ComboBoxUI", pkg + "$ComboUI");
        UIManager.put("SpinnerUI", pkg + "$SpinnerUI");
        UIManager.put("ScrollBarUI", pkg + "$ScrollBarUI");
        UIManager.put("ProgressBarUI", pkg + "$ProgressUI");
        UIManager.put("SplitPaneUI", "javax.swing.plaf.basic.BasicSplitPaneUI");

        FontUIResource base = new FontUIResource(Theme.BASE);
        for (String k : new String[]{"Label", "Button", "ToggleButton", "CheckBox", "RadioButton", "ComboBox", "List",
                "TextField", "FormattedTextField", "Spinner", "Table", "TableHeader", "ProgressBar",
                "OptionPane", "Menu", "MenuItem", "PopupMenu", "TitledBorder"}) {
            UIManager.put(k + ".font", base);
        }
        UIManager.put("ToolTip.font", new FontUIResource(Theme.SMALL));

        color("Panel.background", Theme.PAGE);
        color("OptionPane.background", Theme.PAGE);
        color("Label.foreground", Theme.TEXT);
        color("CheckBox.background", Theme.SURFACE);
        color("CheckBox.foreground", Theme.TEXT);
        UIManager.put("CheckBox.icon", new CheckIcon());
        UIManager.put("CheckBox.border", BorderFactory.createEmptyBorder(6, 0, 6, 0));
        color("Viewport.background", Theme.SURFACE);
        color("ScrollPane.background", Theme.SURFACE);
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
        color("SplitPane.background", Theme.PAGE);
        UIManager.put("SplitPane.dividerSize", Theme.S4);
        UIManager.put("SplitPaneDivider.border", BorderFactory.createEmptyBorder());
        UIManager.put("SplitPane.border", BorderFactory.createEmptyBorder());

        color("ToolTip.background", Theme.TEXT);
        color("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(6, 8, 6, 8));

        color("List.selectionBackground", Theme.SELECTION);
        color("List.selectionForeground", Theme.TEXT);
        color("ComboBox.selectionBackground", Theme.SELECTION);
        color("ComboBox.selectionForeground", Theme.TEXT);
        color("ComboBox.background", Theme.SURFACE);
        UIManager.put("PopupMenu.border", BorderFactory.createLineBorder(Theme.BORDER));
        UIManager.put("ComboBox.squareButton", false);

        Border field = BorderFactory.createCompoundBorder(new RoundBorder(Theme.BORDER, 10),
                BorderFactory.createEmptyBorder(6, 10, 6, 10));
        UIManager.put("TextField.border", field);
        UIManager.put("FormattedTextField.border", field);
        color("TextField.selectionBackground", Theme.SELECTION);
        color("TextField.selectionForeground", Theme.TEXT);
        color("TextField.caretForeground", Theme.TEXT);
        color("TextField.inactiveBackground", Theme.SURFACE);

        UIManager.put("Table.focusCellHighlightBorder", BorderFactory.createEmptyBorder());
        color("Table.background", Theme.SURFACE);
        color("TableHeader.background", Theme.SURFACE);
        UIManager.put("TableHeader.cellBorder", BorderFactory.createEmptyBorder());
    }

    private static void color(String key, Color c) { UIManager.put(key, new ColorUIResource(c)); }

    private static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        return g2;
    }

    /** Fixed control height, so a toolbar's buttons, boxes and spinners line up. */
    private static Dimension controlSize(Dimension d) { return new Dimension(d.width, Theme.CONTROL_H); }

    // ---------------------------------------------------------------- borders

    /** A 1px rounded outline; turns accent-soft while a text field has focus. */
    public static class RoundBorder extends AbstractBorder {
        private final Color color;
        private final int arc;
        public RoundBorder(Color color, int arc) { this.color = color; this.arc = arc; }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = smooth(g);
            g2.setColor(c.hasFocus() && c instanceof javax.swing.text.JTextComponent ? Theme.ACCENT_SOFT : color);
            g2.drawRoundRect(x, y, w - 1, h - 1, arc, arc);
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(1, 1, 1, 1); }
        @Override public Insets getBorderInsets(Component c, Insets i) { i.set(1, 1, 1, 1); return i; }
    }

    // ---------------------------------------------------------------- buttons

    public static class ButtonUI extends BasicButtonUI {
        private static final ButtonUI INSTANCE = new ButtonUI();
        public static ComponentUI createUI(JComponent c) { return INSTANCE; }

        @Override protected void installDefaults(AbstractButton b) {
            super.installDefaults(b);
            b.setOpaque(false);
            b.setRolloverEnabled(true);
            b.setFocusPainted(false);
            b.setContentAreaFilled(false);
            b.setFont(Theme.SEMIBOLD);
            b.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override public Dimension getPreferredSize(JComponent c) {
            Dimension d = super.getPreferredSize(c);
            return "nav".equals(c.getClientProperty(VARIANT)) ? d : controlSize(d);
        }

        @Override public void paint(Graphics g, JComponent c) {
            AbstractButton b = (AbstractButton) c;
            if ("nav".equals(b.getClientProperty(VARIANT))) { paintNav(g, b); return; }
            ButtonModel m = b.getModel();
            boolean primary = "primary".equals(b.getClientProperty(VARIANT));
            boolean hover = m.isRollover() && b.isEnabled(), down = m.isArmed() && m.isPressed();
            Color fill, line, ink;
            if (primary) {
                fill = down ? Theme.ACCENT.darker() : hover ? Theme.ACCENT_HOVER : Theme.ACCENT;
                line = null;
                ink = Color.WHITE;
            } else {
                fill = down ? Theme.NEUTRAL : hover ? Theme.HOVER : Theme.SURFACE;
                line = Theme.BORDER;
                ink = Theme.TEXT;
            }
            if (!b.isEnabled()) {
                fill = primary ? Theme.mix(Theme.ACCENT, Theme.SURFACE, 0.55) : Theme.SURFACE;
                ink = primary ? Color.WHITE : Theme.TEXT_MUTED;
            }
            Graphics2D g2 = smooth(g);
            int w = c.getWidth(), h = c.getHeight(), arc = Theme.RADIUS_CONTROL * 2;
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);
            if (line != null) {
                g2.setColor(line);
                g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
            }
            if (b.isFocusOwner()) focusRing(g2, w, h);
            text(g2, b, ink, w, h);
            g2.dispose();
        }

        /** Top navigation item: secondary text, primary when hovered or current, accent underline when current. */
        private static void paintNav(Graphics g, AbstractButton b) {
            boolean selected = Boolean.TRUE.equals(b.getClientProperty(SELECTED));
            boolean hover = b.getModel().isRollover() && b.isEnabled();
            Graphics2D g2 = smooth(g);
            int w = b.getWidth(), h = b.getHeight();
            if (hover && !selected) {
                g2.setColor(Theme.HOVER);
                g2.fillRoundRect(2, (h - 32) / 2, w - 4, 32, 16, 16);
            }
            if (selected) {
                g2.setColor(b.isEnabled() ? Theme.ACCENT : Theme.ACCENT_SOFT);
                g2.fillRect(Theme.S3, h - 2, w - 2 * Theme.S3, 2);
            }
            if (b.isFocusOwner()) {
                g2.setColor(Theme.ACCENT_SOFT);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(2, (h - 32) / 2, w - 5, 31, 16, 16);
            }
            Color ink = !b.isEnabled() ? Theme.TEXT_MUTED : selected || hover ? Theme.TEXT : Theme.TEXT_SECONDARY;
            text(g2, b, ink, w, h);
            g2.dispose();
        }

        private static void focusRing(Graphics2D g2, int w, int h) {
            g2.setColor(Theme.ACCENT_SOFT);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(1, 1, w - 3, h - 3, 14, 14);
        }

        private static void text(Graphics2D g2, AbstractButton b, Color ink, int w, int h) {
            g2.setFont(b.getFont());
            g2.setColor(ink);
            FontMetrics fm = g2.getFontMetrics();
            String text = b.getText() == null ? "" : b.getText();
            g2.drawString(text, (w - fm.stringWidth(text)) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
        }
    }

    /** Marks a button as the main action of its screen. */
    public static <T extends AbstractButton> T primary(T b) {
        b.putClientProperty(VARIANT, "primary");
        return b;
    }

    // ---------------------------------------------------------------- check boxes

    /** 16px rounded box; filled accent with a white tick when selected. */
    private static class CheckIcon implements Icon {
        public int getIconWidth() { return 16; }
        public int getIconHeight() { return 16; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            AbstractButton b = (AbstractButton) c;
            boolean on = b.isSelected();
            Graphics2D g2 = smooth(g);
            g2.setColor(on ? Theme.ACCENT : Theme.SURFACE);
            g2.fillRoundRect(x, y, 15, 15, 8, 8);
            if (!on) {
                g2.setColor(b.getModel().isRollover() ? Theme.TEXT_MUTED : Theme.BORDER);
                g2.drawRoundRect(x, y, 15, 15, 8, 8);
            } else {
                Path2D p = new Path2D.Double();
                p.moveTo(x + 4, y + 8);
                p.lineTo(x + 7, y + 11);
                p.lineTo(x + 12, y + 5);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(p);
            }
            if (b.isFocusOwner()) {
                g2.setColor(Theme.ACCENT_SOFT);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(x - 2, y - 2, 19, 19, 10, 10);
            }
            g2.dispose();
        }
    }

    // ---------------------------------------------------------------- combo boxes

    private static void chevron(Graphics2D g2, int cx, int cy, boolean up, Color color) {
        Path2D p = new Path2D.Double();
        int d = up ? -1 : 1;
        p.moveTo(cx - 4, cy - 2 * d);
        p.lineTo(cx, cy + 2 * d);
        p.lineTo(cx + 4, cy - 2 * d);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(p);
    }

    private static class ChevronButton extends JButton {
        private final boolean up;
        private final int width;
        private final boolean hoverFill;
        ChevronButton(boolean up, int width, boolean hoverFill) {
            this.up = up;
            this.width = width;
            this.hoverFill = hoverFill;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder());
            setContentAreaFilled(false);
            setFocusable(false);
            setRolloverEnabled(true);
        }
        @Override public void updateUI() { setUI(new BasicButtonUI()); }
        @Override public Dimension getPreferredSize() { return new Dimension(width, 14); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            if (hoverFill && getModel().isRollover()) {
                g2.setColor(Theme.HOVER);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
            chevron(g2, getWidth() / 2 - (hoverFill ? 0 : 2), getHeight() / 2, up,
                    isEnabled() ? Theme.TEXT_SECONDARY : Theme.TEXT_MUTED);
            g2.dispose();
        }
    }

    public static class ComboUI extends BasicComboBoxUI {
        public static ComponentUI createUI(JComponent c) { return new ComboUI(); }
        private boolean over;
        private final MouseAdapter hover = new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { over = true; comboBox.repaint(); }
            @Override public void mouseExited(MouseEvent e) { over = false; comboBox.repaint(); }
        };

        @Override protected void installDefaults() {
            super.installDefaults();
            comboBox.setOpaque(false);
            comboBox.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
            comboBox.setBackground(Theme.SURFACE);
            comboBox.setForeground(Theme.TEXT);
            comboBox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            padding = new InsetsUIResource(0, 10, 0, 4);
            comboBox.addMouseListener(hover);
        }

        @Override protected void uninstallDefaults() {
            comboBox.removeMouseListener(hover);
            super.uninstallDefaults();
        }

        @Override protected JButton createArrowButton() {
            JButton b = new ChevronButton(false, 28, false);
            b.setName("ComboBox.arrowButton");
            return b;
        }

        @Override public Dimension getPreferredSize(JComponent c) { return controlSize(super.getPreferredSize(c)); }
        @Override public Dimension getMinimumSize(JComponent c) { return controlSize(super.getMinimumSize(c)); }

        @Override public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = smooth(g);
            int w = c.getWidth(), h = c.getHeight(), arc = Theme.RADIUS_CONTROL * 2;
            g2.setColor(over && c.isEnabled() ? Theme.HOVER : Theme.SURFACE);
            g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);
            g2.setColor(comboBox.isPopupVisible() || comboBox.hasFocus() ? Theme.ACCENT_SOFT : Theme.BORDER);
            g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
            g2.dispose();
            if (!comboBox.isEditable()) paintCurrentValue(g, rectangleForCurrentValue(), false);
        }

        @Override public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) { }

        @Override public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
            Component r = comboBox.getRenderer().getListCellRendererComponent(listBox, comboBox.getSelectedItem(), -1, false, false);
            r.setFont(comboBox.getFont());
            r.setForeground(comboBox.isEnabled() ? Theme.TEXT : Theme.TEXT_MUTED);
            if (r instanceof JComponent jc) jc.setOpaque(false);
            currentValuePane.paintComponent(g, r, comboBox, bounds.x, bounds.y, bounds.width, bounds.height,
                    r instanceof JComponent);
        }
    }

    // ---------------------------------------------------------------- spinners

    public static class SpinnerUI extends BasicSpinnerUI {
        public static ComponentUI createUI(JComponent c) { return new SpinnerUI(); }

        @Override protected void installDefaults() {
            super.installDefaults();
            spinner.setOpaque(false);
            spinner.setBorder(new RoundBorder(Theme.BORDER, Theme.RADIUS_CONTROL * 2));
        }

        @Override protected Component createNextButton() {
            ChevronButton b = new ChevronButton(true, 24, true);
            b.setName("Spinner.nextButton");
            installNextButtonListeners(b);
            return b;
        }

        @Override protected Component createPreviousButton() {
            ChevronButton b = new ChevronButton(false, 24, true);
            b.setName("Spinner.previousButton");
            installPreviousButtonListeners(b);
            return b;
        }

        @Override protected JComponent createEditor() {
            JComponent editor = super.createEditor();
            styleEditor(editor);
            return editor;
        }

        @Override protected void replaceEditor(JComponent oldEditor, JComponent newEditor) {
            styleEditor(newEditor);
            super.replaceEditor(oldEditor, newEditor);
        }

        private static void styleEditor(JComponent editor) {
            editor.setOpaque(false);
            if (editor instanceof JSpinner.DefaultEditor de) {
                JFormattedTextField tf = de.getTextField();
                tf.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 4));
                tf.setOpaque(false);
            }
        }

        // BasicSpinnerUI leaves sizing to its layout manager, so ask the layout and pin the height.
        @Override public Dimension getPreferredSize(JComponent c) { return controlSize(c.getLayout().preferredLayoutSize(c)); }

        @Override public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = smooth(g);
            g2.setColor(Theme.SURFACE);
            g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, Theme.RADIUS_CONTROL * 2, Theme.RADIUS_CONTROL * 2);
            g2.dispose();
            super.paint(g, c);
        }
    }

    // ---------------------------------------------------------------- scroll bars

    public static class ScrollBarUI extends BasicScrollBarUI {
        public static ComponentUI createUI(JComponent c) { return new ScrollBarUI(); }

        @Override protected void configureScrollBarColors() {
            thumbColor = new Color(0xcfcfcf);
            trackColor = Theme.SURFACE;
        }

        @Override protected JButton createDecreaseButton(int o) { return zero(); }
        @Override protected JButton createIncreaseButton(int o) { return zero(); }

        private static JButton zero() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }

        @Override public Dimension getPreferredSize(JComponent c) {
            return scrollbar.getOrientation() == JScrollBar.VERTICAL ? new Dimension(12, 48) : new Dimension(48, 12);
        }

        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(trackColor);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = smooth(g);
            g2.setColor(isDragging || isThumbRollover() ? new Color(0xa3a3a3) : thumbColor);
            int pad = 4;
            if (scrollbar.getOrientation() == JScrollBar.VERTICAL)
                g2.fillRoundRect(r.x + pad, r.y + 4, r.width - 2 * pad, r.height - 8, 4, 4);
            else g2.fillRoundRect(r.x + 4, r.y + pad, r.width - 8, r.height - 2 * pad, 4, 4);
            g2.dispose();
        }
    }

    // ---------------------------------------------------------------- progress bars

    /** A 4px track; the fill is the accent. Text, if any, lives in a label next to it, not on the bar. */
    public static class ProgressUI extends BasicProgressBarUI {
        public static ComponentUI createUI(JComponent c) { return new ProgressUI(); }

        @Override protected void installDefaults() {
            super.installDefaults();
            progressBar.setBorder(BorderFactory.createEmptyBorder());
            progressBar.setOpaque(false);
            progressBar.setStringPainted(false);
        }

        @Override protected void paintDeterminate(Graphics g, JComponent c) {
            JProgressBar pb = (JProgressBar) c;
            Graphics2D g2 = smooth(g);
            int w = c.getWidth(), h = 4, y = (c.getHeight() - h) / 2;
            g2.setColor(Theme.TRACK);
            g2.fillRoundRect(0, y, w, h, h, h);
            int amount = (int) Math.round(w * pb.getPercentComplete());
            if (amount > 0) {
                g2.setColor(Theme.ACCENT);
                g2.fillRoundRect(0, y, Math.max(amount, h), h, h, h);
            }
            g2.dispose();
        }

        @Override protected Dimension getPreferredInnerHorizontal() { return new Dimension(120, 8); }
    }
}
