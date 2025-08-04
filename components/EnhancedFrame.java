package components;

import javax.swing.*;
import java.awt.*;
import java.util.Random;
import java.io.*;
import javax.swing.filechooser.FileNameExtensionFilter;

public class EnhancedFrame extends JFrame {
    private GridPanel gridPanel;
    private StatisticsPanel statisticsPanel;
    private ControlPanel controlPanel;
    private double[][] gasData;
    private static final int ROWS = 20;
    private static final int COLS = 25;
    private double fluidContactDepth = 2500; // Default Fluid Contact Depth in meters

    public EnhancedFrame() {
        initializeData();
        initializeFrame();
        createPanels();
    }

    private void initializeData() {
        gasData = new double[ROWS][COLS];
        generateSampleData();
    }

    private void generateSampleData() {
        Random rand = new Random();
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                gasData[i][j] = rand.nextDouble() * 100; // 0-100%
            }
        }
    }

    private void initializeFrame() {
        setTitle("Geological Data Visualization - Fluid Contact Analysis");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());
    }

    private void createPanels() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;

        statisticsPanel = new StatisticsPanel();
        controlPanel = new ControlPanel(statisticsPanel, gasData);
        gridPanel = new GridPanel(gasData, statisticsPanel);

        // Add grid panel
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.gridheight = 1;
        add(gridPanel, gbc);

        // Add statistics panel
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        gbc.gridheight = 1;
        add(statisticsPanel, gbc);

        // Add control panel
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 3;
        gbc.gridheight = 1;
        add(controlPanel, gbc);
    }

    private void loadDataFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Data files", "txt"));
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            statusLabel.setText("Loading: " + selectedFile.getName());
            loadedFileName = selectedFile.getName();
            try (BufferedReader br = new BufferedReader(new FileReader(selectedFile))) {
                String line;
                int row = 0;
                while ((line = br.readLine()) != null && row < ROWS) {
                    String[] tokens = line.trim().split("[\t, ]+");
                    for (int col = 0; col < Math.min(tokens.length, COLS); col++) {
                        try {
                            gasData[row][col] = Double.parseDouble(tokens[col]);
                        } catch (NumberFormatException ex) {
                            gasData[row][col] = 0;
                        }
                    }
                    row++;
                }
                statusLabel.setText("Data loaded successfully");
                updateGasVolume();
                gridPanel.repaint();
            } catch (IOException ex) {
                statusLabel.setText("Load failed: " + ex.getMessage());
            }
        }
    }

    private void updateGasVolume() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                double baseHorizon = gasData[row][col];
                double topHorizon = baseHorizon - 200; // Top Horizon is 200 meters above Base Horizon
                double gasVolume = Math.max(0, fluidContactDepth - topHorizon);
                gasData[row][col] = gasVolume;
            }
        }
    }

    private void applyFluidContactChange() {
        try {
            fluidContactDepth = Double.parseDouble(depthField.getText());
            statusLabel.setText("Fluid Contact Depth updated to: " + fluidContactDepth + " meters");
            updateGasVolume();
            gridPanel.repaint();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for Fluid Contact Depth", 
                                        "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }
}
