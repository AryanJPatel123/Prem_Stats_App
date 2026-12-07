package pl.ui;

import pl.data.LeagueData;
import pl.data.LeagueData.TableRow;
import pl.data.Models.Fixture;
import pl.data.Models.Team;
import pl.stats.MatchModel;
import pl.stats.MatchModel.Prediction;
import pl.ui.ListTableModel.Col;
import pl.ui.charts.OutcomeBar;
import pl.ui.charts.ScoreHeatmap;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.util.List;

/** Head-to-head probabilities for any pairing, plus a whole-gameweek prediction table. */
public class PredictorPanel extends JPanel implements ListTableModel.DataView {
    private LeagueData data;
    private MatchModel model;
    private final JComboBox<Team> homeBox = new JComboBox<>();
    private final JComboBox<Team> awayBox = new JComboBox<>();
    private final OutcomeBar outcome = new OutcomeBar();
    private final ScoreHeatmap heatmap = new ScoreHeatmap();
    private final JLabel headline = Theme.label(" ", Theme.HERO, Theme.TEXT);
    private final JLabel scorebug = Theme.label(" ", Theme.MONO, Theme.TEXT);
    private final JLabel context = Theme.label(" ", Theme.SMALL, Theme.TEXT_MUTED);
    private final MarketRow[] markets = new MarketRow[8];
    private final JPanel likely = new JPanel(new GridLayout(0, 1, 0, 0));
    private final JComboBox<String> gwBox = new JComboBox<>();
    private final ListTableModel<Object[]> gwModel; // {Fixture, Prediction}
    private boolean updating;

    public PredictorPanel() {
        Theme.page(this);

        JButton swap = new JButton("Swap sides");
        swap.addActionListener(e -> {
            Object h = homeBox.getSelectedItem();
            updating = true;
            homeBox.setSelectedItem(awayBox.getSelectedItem());
            awayBox.setSelectedItem(h);
            updating = false;
            predict();
        });
        homeBox.addActionListener(e -> predict());
        awayBox.addActionListener(e -> predict());
        Theme.Toolbar pick = new Theme.Toolbar().title("Match predictor")
                .field("Home", homeBox).field("Away", awayBox).add(swap, 0);

        // ---- hero: the fixture, its expected-goals scorebug, and the three outcomes
        JPanel bugRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bugRow.setOpaque(false);
        bugRow.add(scorebug);
        bugRow.add(Box.createHorizontalStrut(Theme.S3));
        bugRow.add(Theme.label("expected goals", Theme.SMALL, Theme.TEXT_MUTED));

        JPanel heroBody = new JPanel();
        heroBody.setLayout(new BoxLayout(heroBody, BoxLayout.Y_AXIS));
        heroBody.setOpaque(false);
        for (JComponent c : new JComponent[]{headline, bugRow, context, outcome}) c.setAlignmentX(Component.LEFT_ALIGNMENT);
        bugRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        outcome.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        heroBody.add(headline);
        heroBody.add(Box.createVerticalStrut(Theme.S1));
        heroBody.add(bugRow);
        heroBody.add(Box.createVerticalStrut(Theme.S1));
        heroBody.add(context);
        heroBody.add(Box.createVerticalStrut(Theme.S6));
        heroBody.add(outcome);
        Theme.Card hero = new Theme.Card(new BorderLayout(), Theme.S6);
        hero.add(heroBody, BorderLayout.CENTER);

        // ---- markets: eight probabilities with their fair odds, as two short lists
        JPanel goals = column("Goals"), sides = column("Each side");
        for (int i = 0; i < markets.length; i++) {
            markets[i] = new MarketRow();
            (i < 4 ? goals : sides).add(markets[i]);
        }
        JPanel marketCols = new JPanel(new GridLayout(1, 2, Theme.S8, 0));
        marketCols.setOpaque(false);
        marketCols.add(goals);
        marketCols.add(sides);
        JPanel marketBody = new JPanel(new BorderLayout());
        marketBody.setOpaque(false);
        marketBody.add(marketCols, BorderLayout.NORTH);
        Theme.Card marketCard = Theme.titled("Markets",
                Theme.label("probability   fair odds", Theme.MONO_SMALL, Theme.TEXT_MUTED), marketBody);

        JPanel left = new JPanel(new BorderLayout(0, Theme.S4));
        left.setOpaque(false);
        left.add(hero, BorderLayout.NORTH);
        left.add(marketCard, BorderLayout.CENTER);

        // ---- scorelines: the heatmap and the five likeliest scores
        likely.setOpaque(false);
        JPanel scoreBody = new JPanel(new BorderLayout(0, Theme.S4));
        scoreBody.setOpaque(false);
        JPanel likelyWrap = new JPanel(new BorderLayout());
        likelyWrap.setOpaque(false);
        likelyWrap.add(likely, BorderLayout.NORTH);
        scoreBody.add(heatmap, BorderLayout.NORTH);
        scoreBody.add(likelyWrap, BorderLayout.CENTER);
        Theme.Card scoreCard = Theme.titled("Scorelines",
                Theme.label("% chance of each score", Theme.SMALL, Theme.TEXT_MUTED), scoreBody);

        JPanel matchArea = new JPanel(new BorderLayout(Theme.S4, 0));
        matchArea.setOpaque(false);
        matchArea.add(left, BorderLayout.CENTER);
        matchArea.add(scoreCard, BorderLayout.EAST);

        // ---- bottom: gameweek predictions
        Theme.StripedRenderer right = new Theme.StripedRenderer().align(SwingConstants.RIGHT);
        Theme.StripedRenderer mono = new Theme.StripedRenderer().mono().align(SwingConstants.CENTER);
        Theme.StripedRenderer monoMuted = new Theme.StripedRenderer().mono().secondary().align(SwingConstants.CENTER);
        gwModel = new ListTableModel<>(List.of(
                new Col<Object[]>("Home", String.class, 140, r -> data.team(fx(r).homeId()).name(), right),
                new Col<Object[]>("Away", String.class, 140, r -> data.team(fx(r).awayId()).name()),
                new Col<Object[]>("Home win", Double.class, 76, r -> pr(r).homeWin(), new Theme.PercentRenderer()),
                new Col<Object[]>("Draw", Double.class, 64, r -> pr(r).draw(), new Theme.PercentRenderer()),
                new Col<Object[]>("Away win", Double.class, 76, r -> pr(r).awayWin(), new Theme.PercentRenderer()),
                new Col<Object[]>("xG", String.class, 112,
                        r -> String.format("%.2f – %.2f", pr(r).homeXg(), pr(r).awayXg()), monoMuted),
                new Col<Object[]>("Likely score", String.class, 88, r -> score(pr(r).topScores(1).get(0)), monoMuted),
                new Col<Object[]>("Over 2.5", Double.class, 72, r -> pr(r).over(2.5), new Theme.PercentRenderer()),
                new Col<Object[]>("BTTS", Double.class, 64, r -> pr(r).bothTeamsScore(), new Theme.PercentRenderer()),
                new Col<Object[]>("Result", String.class, 72, r -> fx(r).hasResult()
                        ? fx(r).homeGoals() + " – " + fx(r).awayGoals() : "", mono)
        ));
        JTable gwTable = gwModel.createTable();
        gwTable.getSelectionModel().addListSelectionListener(e -> {
            Object[] r = gwModel.selected(gwTable);
            if (!e.getValueIsAdjusting() && r != null) showFixture(fx(r).homeId(), fx(r).awayId());
        });
        gwBox.addActionListener(e -> fillGameweek());

        JPanel gwPanel = new JPanel(new BorderLayout(0, Theme.S3));
        gwPanel.setOpaque(false);
        Theme.Toolbar gwHeader = new Theme.Toolbar()
                .add(Theme.label("Gameweek predictions", Theme.H2, Theme.TEXT), Theme.S4)
                .add(gwBox, Theme.S4)
                .add(Theme.label("Select a row to load it above", Theme.SMALL, Theme.TEXT_MUTED), 0);
        gwPanel.add(gwHeader, BorderLayout.NORTH);
        gwPanel.add(ListTableModel.scroll(gwTable), BorderLayout.CENTER);

        gwPanel.setMinimumSize(new Dimension(0, 160));
        gwPanel.setPreferredSize(new Dimension(0, 200));
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, matchArea, gwPanel);
        split.setResizeWeight(1.0); // extra height goes to the match; the gameweek table keeps ~4 rows
        split.setBorder(null);
        split.setOpaque(false);

        add(pick, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
    }

    private static JPanel column(String title) {
        JPanel p = new JPanel(new GridLayout(0, 1, 0, 0));
        p.setOpaque(false);
        JLabel l = Theme.label(title, Theme.SMALL, Theme.TEXT_MUTED);
        l.setVerticalAlignment(SwingConstants.BOTTOM);
        p.add(l);
        return p;
    }

    private static Fixture fx(Object[] r) { return (Fixture) r[0]; }
    private static Prediction pr(Object[] r) { return (Prediction) r[1]; }
    private static String score(double[] s) { return (int) s[0] + " – " + (int) s[1]; }

    @Override public void setData(LeagueData data, MatchModel model) {
        this.data = data;
        this.model = model;
        updating = true;
        Object h = homeBox.getSelectedItem(), a = awayBox.getSelectedItem();
        homeBox.removeAllItems();
        awayBox.removeAllItems();
        data.teams().forEach(t -> { homeBox.addItem(t); awayBox.addItem(t); });
        gwBox.removeAllItems();
        for (int g = 1; g <= data.maxGameweek(); g++) gwBox.addItem("Gameweek " + g);
        gwBox.setSelectedItem("Gameweek " + data.nextGameweek());
        updating = false;
        fillGameweek();

        // Default to the first upcoming fixture.
        if (h instanceof Team ht && a instanceof Team at) showFixture(ht.id(), at.id());
        else data.remaining().stream().findFirst().ifPresentOrElse(
                f -> showFixture(f.homeId(), f.awayId()),
                () -> { homeBox.setSelectedIndex(0); awayBox.setSelectedIndex(1); });
    }

    public void showFixture(int homeId, int awayId) {
        updating = true;
        homeBox.setSelectedItem(data.team(homeId));
        awayBox.setSelectedItem(data.team(awayId));
        updating = false;
        predict();
    }

    private void fillGameweek() {
        if (updating || data == null || gwBox.getSelectedItem() == null) return;
        String gw = (String) gwBox.getSelectedItem();
        gwModel.setRows(data.fixtures().stream()
                .filter(f -> f.gameweek() != null && gw.equals("Gameweek " + f.gameweek()))
                .map(f -> new Object[]{f, model.predict(f.homeId(), f.awayId())})
                .toList());
    }

    private void predict() {
        if (updating || data == null) return;
        Team home = (Team) homeBox.getSelectedItem(), away = (Team) awayBox.getSelectedItem();
        if (home == null || away == null) return;
        if (home.id() == away.id()) {
            headline.setText("Pick two different clubs");
            return;
        }
        Prediction p = model.predict(home.id(), away.id());
        String hs = home.shortName(), as = away.shortName();
        headline.setText(home.name() + " v " + away.name());
        scorebug.setText(Theme.scorebug(hs, String.format("%.2f", p.homeXg()), String.format("%.2f", p.awayXg()), as));

        TableRow hr = row(home.id()), ar = row(away.id());
        context.setText(String.format("%s %s, %s %s in the table   ·   attack / defence  %s %.2f / %.2f,  %s %.2f / %.2f",
                hs, Theme.ordinal(hr.position), as, Theme.ordinal(ar.position),
                hs, model.attack(home.id()), model.defence(home.id()),
                as, model.attack(away.id()), model.defence(away.id())));

        outcome.setData(home.name(), p.homeWin(), p.draw(), p.awayWin(), away.name());
        heatmap.setData(p.matrix(), hs, as);

        markets[0].set("Over 1.5 goals", p.over(1.5));
        markets[1].set("Over 2.5 goals", p.over(2.5));
        markets[2].set("Over 3.5 goals", p.over(3.5));
        markets[3].set("Both teams score", p.bothTeamsScore());
        markets[4].set(hs + " clean sheet", p.homeCleanSheet());
        markets[5].set(as + " clean sheet", p.awayCleanSheet());
        markets[6].set(hs + " win by 2+", p.homeWinBy(2));
        markets[7].set(as + " win by 2+", p.awayWinBy(2));

        likely.removeAll();
        for (double[] s : p.topScores(5)) {
            JPanel r = new JPanel(new BorderLayout());
            r.setOpaque(false);
            r.add(Theme.label(Theme.scorebug(hs, String.valueOf((int) s[0]), String.valueOf((int) s[1]), as),
                    Theme.MONO_SMALL, Theme.TEXT), BorderLayout.WEST);
            r.add(Theme.label(Theme.pct(s[2]), Theme.MONO_SMALL, Theme.TEXT_SECONDARY), BorderLayout.EAST);
            r.setPreferredSize(new Dimension(0, 20));
            likely.add(r);
        }
        likely.revalidate();
        repaint();
    }

    private TableRow row(int teamId) {
        return data.table().stream().filter(r -> r.team.id() == teamId).findFirst().orElseThrow();
    }

    /** One market: label, a thin probability bar, the probability and its fair decimal odds. 32px tall. */
    private static final class MarketRow extends JComponent {
        private String label = "";
        private double p;

        void set(String label, double p) { this.label = label; this.p = p; repaint(); }

        @Override public Dimension getPreferredSize() { return new Dimension(280, Theme.ROW_H); }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Theme.antialias(g);
            int w = getWidth(), h = getHeight();
            g.setFont(Theme.BASE);
            FontMetrics fm = g.getFontMetrics();
            int baseline = (h - fm.getHeight()) / 2 + fm.getAscent();
            g.setColor(Theme.TEXT_SECONDARY);
            g.drawString(label, 0, baseline);

            g.setFont(Theme.MONO);
            FontMetrics mm = g.getFontMetrics();
            String odds = p > 0 ? String.format("%.2f", 1 / p) : "-";
            String pct = Theme.pct(p);
            int oddsW = mm.stringWidth("00.00"), pctW = mm.stringWidth("100.0%");
            int oddsX = w - oddsW, pctX = oddsX - Theme.S4 - pctW;
            g.setColor(Theme.TEXT_MUTED);
            g.drawString(odds, w - mm.stringWidth(odds), baseline);
            g.setColor(Theme.TEXT);
            g.drawString(pct, pctX + pctW - mm.stringWidth(pct), baseline);

            int trackX = 132, trackW = pctX - Theme.S4 - trackX, y = h / 2 - 2;
            if (trackW > 24) {
                g.setColor(Theme.TRACK);
                g.fillRoundRect(trackX, y, trackW, 4, 4, 4);
                g.setColor(Theme.TEXT_MUTED);
                g.fillRoundRect(trackX, y, Math.max(4, (int) Math.round(trackW * p)), 4, 4, 4);
            }
            g.setColor(Theme.GRID);
            g.fillRect(0, h - 1, w, 1);
            g.dispose();
        }
    }
}
