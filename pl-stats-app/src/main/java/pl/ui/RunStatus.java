package pl.ui;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import java.awt.FlowLayout;

/**
 * Status of a long job, for a toolbar: a thin accent bar while it runs, then quiet text once done
 * (e.g. "10,000 seasons simulated"). Never a filled pill that could be mistaken for a button.
 */
public class RunStatus extends JPanel {
    private final JProgressBar bar = new JProgressBar(0, 100);
    private final JLabel text = Theme.label(" ", Theme.MONO_SMALL, Theme.TEXT_MUTED);

    public RunStatus(String initial) {
        super(new FlowLayout(FlowLayout.LEFT, 0, 0));
        setOpaque(false);
        bar.setPreferredSize(new java.awt.Dimension(96, Theme.CONTROL_H));
        bar.setVisible(false);
        add(bar);
        add(javax.swing.Box.createHorizontalStrut(Theme.S2));
        add(text);
        text.setText(initial);
    }

    public void running(int percent, String label) {
        bar.setVisible(true);
        bar.setValue(percent);
        text.setText(label);
    }

    public void done(String label) {
        bar.setVisible(false);
        text.setText(label);
    }
}
