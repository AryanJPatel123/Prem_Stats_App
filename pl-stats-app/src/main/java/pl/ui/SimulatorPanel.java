package pl.ui;

import pl.data.LeagueData;
import pl.stats.MatchModel;
import pl.stats.SeasonSimulator;
import pl.stats.SeasonSimulator.TeamOutlook;
import pl.ui.ListTableModel.Col;
import pl.ui.charts.BarChart;
import pl.ui.charts.PositionChart;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.ToDoubleFunction;

/** Monte Carlo season outcomes: title, top four, relegation, expected points. */
public class SimulatorPanel extends JPanel implements ListTableModel.DataView {
    private LeagueData data;
    private MatchModel model;
    private List<TeamOutlook> results = List.of();
    private final ListTableModel<TeamOutlook> tableModel;
    private final JTable table;
    private final JSpinner sims = new JSpinner(new SpinnerNumberModel(10000, 1000, 200000, 5000));
    private final JButton run = Look.primary(new JButton("Run simulation"));
    private final RunStatus status = new RunStatus("Not run yet");
    private final JComboBox<String> chartMetric = new JComboBox<>(new String[]{
            "Title chance", "Top-four chance", "Relegation chance", "Expected final points"});
    private final BarChart chart = new BarChart();
    private final PositionChart positions = new PositionChart();
    private final JLabel positionCaption = Theme.label(" ", Theme.SMALL, Theme.TEXT_MUTED);

    public SimulatorPanel() {
        Theme.page(this);

        Theme.StripedRenderer secondary = new Theme.StripedRenderer().secondary().align(SwingConstants.RIGHT);
        tableModel = new ListTableModel<>(List.of(
                new Col<TeamOutlook>("Club", String.class, 160, o -> o.team().name()),
                new Col<TeamOutlook>("Pts now", Integer.class, 76, TeamOutlook::currentPoints, secondary),
                new Col<TeamOutlook>("Exp. pts", Double.class, 72, TeamOutlook::expectedPoints,
                        new Theme.NumberRenderer("%.1f")),
                new Col<TeamOutlook>("Exp. pos", Double.class, 72, TeamOutlook::expectedPosition,
                        new Theme.NumberRenderer("%.1f")),
                new Col<TeamOutlook>("Title", Double.class, 72, TeamOutlook::champion, new Theme.PercentRenderer()),
                new Col<TeamOutlook>("Top 4", Double.class, 72, TeamOutlook::topFour, new Theme.PercentRenderer()),
                new Col<TeamOutlook>("Top 7", Double.class, 72, TeamOutlook::topSeven, new Theme.PercentRenderer()),
                new Col<TeamOutlook>("Relegated", Double.class, 84, TeamOutlook::relegated, new Theme.PercentRenderer())
        ));
        table = tableModel.createTable();
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) redrawPositions(); });

        Theme.Toolbar top = new Theme.Toolbar().title("Season simulator")
                .field("Simulations", sims).add(run, Theme.S4).add(status, Theme.S6)
                .field("Chart", chartMetric);
        run.addActionListener(e -> simulate());
        chartMetric.addActionListener(e -> redrawChart());

        JScrollPane chartScroll = new JScrollPane(chart);
        chartScroll.setBorder(null);
        chartScroll.getViewport().setBackground(Theme.SURFACE);
        chartScroll.getVerticalScrollBar().setUnitIncrement(Theme.ROW_H);

        Theme.Card positionCard = Theme.titled("Finishing position", positionCaption, positions);
        positionCard.setPreferredSize(new Dimension(0, 240));

        JPanel right = new JPanel(new BorderLayout(0, Theme.S4));
        right.setOpaque(false);
        right.add(Theme.framed(chartScroll), BorderLayout.CENTER);
        right.add(positionCard, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, ListTableModel.scroll(table), right);
        split.setResizeWeight(0.55);
        split.setBorder(null);
        split.setOpaque(false);

        add(top, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
        add(Theme.note("Plays out every remaining fixture thousands of times with the match model, starting from the current table. "
                + "Top 7 are the European places. Ties are broken on goal difference, then goals scored."), BorderLayout.SOUTH);
    }

    @Override public void setData(LeagueData data, MatchModel model) {
        this.data = data;
        this.model = model;
        simulate();
    }

    private void simulate() {
        if (data == null) return;
        int n = (Integer) sims.getValue();
        run.setEnabled(false);
        status.running(0, "Simulating");
        new SwingWorker<List<TeamOutlook>, Integer>() {
            @Override protected List<TeamOutlook> doInBackground() {
                return SeasonSimulator.run(data, model, n, this::setProgress);
            }
            {
                addPropertyChangeListener(e -> {
                    if ("progress".equals(e.getPropertyName())) status.running((Integer) e.getNewValue(), "Simulating");
                });
            }
            @Override protected void done() {
                try {
                    results = get();
                    tableModel.setRows(results);
                    status.done(String.format("%,d seasons simulated", n));
                    redrawChart();
                    redrawPositions();
                } catch (Exception ex) {
                    status.done("Simulation failed: " + ex.getMessage());
                } finally {
                    run.setEnabled(true);
                }
            }
        }.execute();
    }

    private void redrawChart() {
        if (results.isEmpty()) return;
        int metric = chartMetric.getSelectedIndex();
        ToDoubleFunction<TeamOutlook> f = switch (metric) {
            case 0 -> TeamOutlook::champion;
            case 1 -> TeamOutlook::topFour;
            case 2 -> TeamOutlook::relegated;
            default -> TeamOutlook::expectedPoints;
        };
        List<TeamOutlook> sorted = new ArrayList<>(results);
        sorted.sort(Comparator.comparingDouble(f).reversed());
        if (metric != 3) sorted.removeIf(o -> f.applyAsDouble(o) < 0.0005); // hide clubs with ~no chance
        chart.setData((String) chartMetric.getSelectedItem(),
                sorted.stream().map(o -> o.team().name()).toList(),
                sorted.stream().mapToDouble(f).toArray(),
                metric == 2 ? Theme.BAD : Theme.ACCENT,
                metric == 3 ? v -> String.format("%.1f", v) : v -> v == 0 ? "0%" : Theme.pct(v));
        chart.setCaption(metric == 3 ? "points, all clubs" : "clubs with any chance");
    }

    private void redrawPositions() {
        if (results.isEmpty()) return;
        TeamOutlook sel = tableModel.selected(table);
        if (sel == null) sel = results.get(0);
        positions.setData(sel.positionProbs());
        positionCaption.setText(sel.team().name() + " · select a club in the table");
    }
}
