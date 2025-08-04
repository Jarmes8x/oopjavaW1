package components;

import javax.swing.*;
import java.awt.*;

public class StatisticsPanel extends JPanel {
    private JLabel statisticsLabel;

    public StatisticsPanel() {
        setLayout(new BorderLayout());
        statisticsLabel = new JLabel("Statistics will be displayed here.", SwingConstants.CENTER);
        add(statisticsLabel, BorderLayout.CENTER);
    }

    public void updateStatistics(String statistics) {
        statisticsLabel.setText(statistics);
    }
}
