package components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ControlPanel extends JPanel {
    private StatisticsPanel statisticsPanel;
    private double[][] gasData;

    public ControlPanel(StatisticsPanel statisticsPanel, double[][] gasData) {
        this.statisticsPanel = statisticsPanel;
        this.gasData = gasData;
        setLayout(new FlowLayout());
        initializeButtons();
    }

    private void initializeButtons() {
        JButton calculateButton = new JButton("Calculate Statistics");
        calculateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                calculateStatistics();
            }
        });
        add(calculateButton);
    }

    private void calculateStatistics() {
        double sum = 0;
        double max = Double.MIN_VALUE;
        double min = Double.MAX_VALUE;
        int count = 0;

        for (double[] row : gasData) {
            for (double value : row) {
                sum += value;
                max = Math.max(max, value);
                min = Math.min(min, value);
                count++;
            }
        }

        double average = sum / count;
        String statistics = String.format("Sum: %.2f, Average: %.2f, Max: %.2f, Min: %.2f", sum, average, max, min);
        statisticsPanel.updateStatistics(statistics);
    }
}
