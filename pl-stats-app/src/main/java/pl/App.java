package pl;

import pl.data.FplClient;
import pl.data.LeagueData;
import pl.stats.MatchModel;
import pl.ui.ChartsPanel;
import pl.ui.FixturesPanel;
import pl.ui.ListTableModel.DataView;
import pl.ui.Look;
import pl.ui.ModelCheckPanel;
import pl.ui.PlayersPanel;
import pl.ui.PredictorPanel;
import pl.ui.SimulatorPanel;
import pl.ui.TablePanel;
import pl.ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

/** Premier League Stats - entry point and main window. */
public class App extends JFrame {
    private final FplClient client = new FplClient();
    private final JLabel status = Theme.label("Loading", Theme.SMALL, Theme.TEXT_MUTED);
    private final JButton refresh = new JButton("Refresh data");
    private final CardLayout screens = new CardLayout();
    private final JPanel content = new JPanel(screens);
    private final List<JButton> nav = new ArrayList<>();
    private final List<DataView> views;
    private LeagueData data;
    private MatchModel.Settings settings = MatchModel.Settings.DEFAULT;

    public App() {
        super("Premier League Stats");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 720));
        setSize(1360, 860);
        setLocationRelativeTo(null);

        TablePanel table = new TablePanel();
        PredictorPanel predictor = new PredictorPanel();
        FixturesPanel fixtures = new FixturesPanel(f -> {
            predictor.showFixture(f.homeId(), f.awayId());
            show(4);
        });
        PlayersPanel players = new PlayersPanel();
        ChartsPanel charts = new ChartsPanel();
        SimulatorPanel simulator = new SimulatorPanel();
        ModelCheckPanel modelCheck = new ModelCheckPanel(this::applySettings);
        views = List.of(table, fixtures, players, charts, predictor, simulator, modelCheck);

        String[] names = {"League table", "Fixtures", "Players", "Charts", "Match predictor", "Season simulator", "Model check"};
        JComponent[] panels = {table, fixtures, players, charts, predictor, simulator, modelCheck};
        JPanel navRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        navRow.setOpaque(false);
        for (int i = 0; i < names.length; i++) {
            content.add(panels[i], names[i]);
            JButton b = new JButton(names[i]);
            b.putClientProperty(Look.VARIANT, "nav");
            b.putClientProperty("pl.nav", i);
            b.setBorder(BorderFactory.createEmptyBorder(0, Theme.S3, 0, Theme.S3));
            b.setFont(Theme.SEMIBOLD);
            b.setPreferredSize(new Dimension(b.getPreferredSize().width, 56));
            b.setToolTipText("Ctrl+" + (i + 1));
            b.setFocusable(false); // reached with Ctrl+1..7, so no focus ring parked on the first item
            final int index = i;
            b.addActionListener(e -> show(index));
            b.setEnabled(false);
            nav.add(b);
            navRow.add(b);
            getRootPane().registerKeyboardAction(e -> { if (b.isEnabled()) show(index); },
                    KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, InputEvent.CTRL_DOWN_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
        }
        content.setBackground(Theme.PAGE);

        // Top bar: wordmark, screens, one action. Neutral, so the purple is left for what matters.
        JPanel top = new JPanel(new BorderLayout(Theme.S8, 0)) {
            @Override protected void paintComponent(java.awt.Graphics g) {
                super.paintComponent(g);
                g.setColor(Theme.HAIRLINE);
                g.fillRect(0, getHeight() - 1, getWidth(), 1);
            }
        };
        top.setBackground(Theme.SURFACE);
        top.setBorder(BorderFactory.createEmptyBorder(0, Theme.S6, 0, Theme.S6));
        top.setPreferredSize(new Dimension(0, 56));
        JLabel wordmark = Theme.label("Premier League Stats", Theme.H2, Theme.TEXT);
        top.add(wordmark, BorderLayout.WEST);
        top.add(navRow, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 12));
        actions.setOpaque(false);
        actions.add(refresh);
        top.add(actions, BorderLayout.EAST);
        refresh.addActionListener(e -> load());

        // Status bar: where the data came from and what the model is doing.
        JPanel bottom = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(java.awt.Graphics g) {
                super.paintComponent(g);
                g.setColor(Theme.HAIRLINE);
                g.fillRect(0, 0, getWidth(), 1);
            }
        };
        bottom.setBackground(Theme.PAGE);
        bottom.setBorder(BorderFactory.createEmptyBorder(0, Theme.S6, 0, Theme.S6));
        bottom.setPreferredSize(new Dimension(0, 28));
        bottom.add(status, BorderLayout.WEST);

        getContentPane().setBackground(Theme.PAGE);
        add(top, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        show(0);
    }

    private void show(int index) {
        for (int i = 0; i < nav.size(); i++) {
            nav.get(i).putClientProperty(Look.SELECTED, i == index);
            nav.get(i).repaint();
        }
        screens.show(content, nav.get(index).getText());
    }

    private void load() {
        refresh.setEnabled(false);
        status.setText("Fetching data from the Fantasy Premier League API");
        new SwingWorker<LeagueData, Void>() {
            @Override protected LeagueData doInBackground() throws Exception {
                return client.load();
            }
            @Override protected void done() {
                refresh.setEnabled(true);
                try {
                    data = get();
                    refit();
                    nav.forEach(b -> b.setEnabled(true));
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    status.setText("Could not load data");
                    JOptionPane.showMessageDialog(App.this, cause.getMessage(), "Load failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    /** Called from the Model Check screen: switch model settings and refresh every screen. */
    private void applySettings(MatchModel.Settings newSettings) {
        settings = newSettings;
        if (data != null) refit();
    }

    private void refit() {
        MatchModel model = MatchModel.fit(data, settings);
        for (DataView v : views) v.setData(data, model);
        String sep = "   ·   ";
        status.setText(client.sourceDescription() + sep + data.results().size() + " results, "
                + data.remaining().size() + " to play, " + data.players().size() + " players" + sep
                + "Model: " + settings.describe() + String.format(", rho %.3f", model.rho()));
    }

    public static void main(String[] args) {
        Look.install();
        SwingUtilities.invokeLater(() -> {
            App app = new App();
            app.setVisible(true);
            app.load();
        });
    }
}
