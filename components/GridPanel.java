package components;

import javax.swing.*;
import java.awt.*;

public class GridPanel extends JPanel {
    private double[][] gasData;
    private StatisticsPanel statisticsPanel;

    public GridPanel(double[][] gasData, StatisticsPanel statisticsPanel) {
        this.gasData = gasData;
        this.statisticsPanel = statisticsPanel;
        setLayout(new GridLayout(gasData.length, gasData[0].length));
        initializeGrid();
    }

    private void initializeGrid() {
        for (int i = 0; i < gasData.length; i++) {
            for (int j = 0; j < gasData[i].length; j++) {
                JPanel cell = new JPanel();
                cell.setBackground(getColorForDensity(gasData[i][j]));
                add(cell);
            }
        }
    }

    private Color getColorForDensity(double density) {
        int red = (int) (255 * (density / 100));
        int green = 255 - red;
        return new Color(red, green, 0);
    }
}
