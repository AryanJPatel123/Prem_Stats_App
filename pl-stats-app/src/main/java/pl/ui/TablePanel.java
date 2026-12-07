package pl.ui;

import pl.data.LeagueData;
import pl.data.LeagueData.TableRow;
import pl.stats.MatchModel;
import pl.ui.ListTableModel.Col;

import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.util.List;

/** The league standings, computed from results, with model attack/defence ratings. */
public class TablePanel extends JPanel implements ListTableModel.DataView {
    private MatchModel model;
    private final ListTableModel<TableRow> tableModel;
    private final JLabel title = Theme.label("League table", Theme.TITLE, Theme.TEXT);
    private final JLabel meta = Theme.label(" ", Theme.MONO_SMALL, Theme.TEXT_MUTED);

    public TablePanel() {
        Theme.page(this);

        // Club and points lead; the working columns sit one step back in secondary ink.
        tableModel = new ListTableModel<>(List.of(
                new Col<TableRow>("Pos", Integer.class, 52, r -> r.position, new ZoneRenderer()),
                new Col<TableRow>("Club", String.class, 200, r -> r.team.name()),
                new Col<TableRow>("P", Integer.class, 40, r -> r.played, secondary()),
                new Col<TableRow>("W", Integer.class, 40, r -> r.won, secondary()),
                new Col<TableRow>("D", Integer.class, 40, r -> r.drawn, secondary()),
                new Col<TableRow>("L", Integer.class, 40, r -> r.lost, secondary()),
                new Col<TableRow>("GF", Integer.class, 44, r -> r.goalsFor, secondary()),
                new Col<TableRow>("GA", Integer.class, 44, r -> r.goalsAgainst, secondary()),
                new Col<TableRow>("GD", Integer.class, 48, TableRow::goalDiff, new SignedRenderer()),
                new Col<TableRow>("Pts", Integer.class, 52, r -> r.points, (Theme.NumberRenderer) new Theme.NumberRenderer("%d").strong()),
                new Col<TableRow>("PPG", Double.class, 56, TableRow::pointsPerGame,
                        (Theme.NumberRenderer) new Theme.NumberRenderer("%.2f").secondary()),
                new Col<TableRow>("Form", String.class, 140, TableRow::lastFive, new Theme.FormRenderer()),
                new Col<TableRow>("Attack", Double.class, 80, r -> model == null ? 0 : model.attack(r.team.id())),
                new Col<TableRow>("Defence", Double.class, 80, r -> model == null ? 0 : model.defence(r.team.id()))
        ));
        JTable table = tableModel.createTable();

        Theme.Toolbar header = new Theme.Toolbar().add(title, 0).right(meta);

        add(header, BorderLayout.NORTH);
        add(ListTableModel.scroll(table), BorderLayout.CENTER);
        add(footer(), BorderLayout.SOUTH);
    }

    private static Theme.NumberRenderer secondary() {
        return (Theme.NumberRenderer) new Theme.NumberRenderer("%d").secondary();
    }

    @Override public void setData(LeagueData data, MatchModel model) {
        this.model = model;
        tableModel.setRows(data.table());
        title.setText("Table after gameweek " + data.lastCompletedGameweek());
        meta.setText(data.results().size() + " matches played");
    }

    private JPanel footer() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setOpaque(false);
        p.add(swatch(Theme.ZONE_UCL, "Champions League 1–4"));
        p.add(Box.createHorizontalStrut(Theme.S5));
        p.add(swatch(Theme.ZONE_EUROPE, "Europe 5–7"));
        p.add(Box.createHorizontalStrut(Theme.S5));
        p.add(swatch(Theme.ZONE_RELEGATION, "Relegation 18–20"));
        p.add(Box.createHorizontalStrut(Theme.S8));
        p.add(Theme.label("Attack above 1.00 scores more than an average side, defence below 1.00 concedes less",
                Theme.SMALL, Theme.TEXT_MUTED));
        return p;
    }

    private static JLabel swatch(Color c, String text) {
        JLabel l = Theme.label(text, Theme.SMALL, Theme.TEXT_SECONDARY);
        l.setIconTextGap(Theme.S2);
        l.setIcon(new javax.swing.Icon() {
            public void paintIcon(Component comp, Graphics g, int x, int y) { g.setColor(c); g.fillRect(x, y, 3, 12); }
            public int getIconWidth() { return 3; }
            public int getIconHeight() { return 12; }
        });
        return l;
    }

    /** Position number with a 3px stripe marking the table zone. */
    private static class ZoneRenderer extends Theme.NumberRenderer {
        private Color zone;
        ZoneRenderer() { super("%d"); setHorizontalAlignment(SwingConstants.CENTER); secondary(); }
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int row, int col) {
            super.getTableCellRendererComponent(t, v, s, f, row, col);
            int pos = v instanceof Integer i ? i : 0;
            int teams = t.getRowCount();
            zone = pos <= 4 ? Theme.ZONE_UCL : pos <= 7 ? Theme.ZONE_EUROPE : pos > teams - 3 ? Theme.ZONE_RELEGATION : null;
            return this;
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (zone != null) { g.setColor(zone); g.fillRect(0, 0, 3, getHeight() - 1); }
        }
    }

    private static class SignedRenderer extends Theme.NumberRenderer {
        SignedRenderer() { super("%d"); }
        @Override protected void setValue(Object v) {
            int n = v instanceof Integer i ? i : 0;
            setText(n > 0 ? "+" + n : String.valueOf(n));
        }
    }
}
