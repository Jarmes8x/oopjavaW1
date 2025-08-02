import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.*;
import java.util.Random;

public class EnhancedGui {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            EnhancedFrame frame = new EnhancedFrame();
            frame.setVisible(true);
        });
    }
}

class EnhancedFrame extends JFrame {
    private GridPanel gridPanel;
    private JTextField depthField;
    private JTextField rowField;
    private JLabel statusLabel;
    private double[][] gasData; // Store gas density data
    private static final int ROWS = 20;
    private static final int COLS = 25;
    private JLabel avgLabel, maxLabel, minLabel, sumLabel, fileLabel;
    private String loadedFileName = "(Random Data)";

    public EnhancedFrame() {
        initializeData();
        initializeFrame();
        createPanels();
    }

    private void initializeData() {
        gasData = new double[ROWS][COLS];
        // Initialize with sample data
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
        setLayout(new BorderLayout());
    }

    private void createPanels() {
        createTopPanel();
        createCenterPanel();
        createEastPanel();
        createSouthPanel();
        createWestPanel();
    }

    private void createTopPanel() {
        JPanel topPanel = new JPanel(new FlowLayout());
        topPanel.setBackground(new Color(255, 245, 243));
        topPanel.setPreferredSize(new Dimension(40, 60));
        
        JLabel titleLabel = new JLabel("Fluid Contact Depth Analysis");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(70, 130, 180));
        
        topPanel.add(titleLabel);
        add(topPanel, BorderLayout.NORTH);
    }

    private void createWestPanel() {
        JPanel westPanel = new JPanel();
        westPanel.setLayout(new BoxLayout(westPanel, BoxLayout.Y_AXIS));
        westPanel.setBackground(new Color(255, 245, 243));
        westPanel.setPreferredSize(new Dimension(200, 20));
        westPanel.setBorder(BorderFactory.createTitledBorder("Controls"));
        
        // Add some control buttons
        JButton zoomInBtn = new JButton("Zoom In");
        JButton zoomOutBtn = new JButton("Zoom Out");
        JButton resetBtn = new JButton("Reset View");
        
        zoomInBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        zoomOutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        resetBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        westPanel.add(Box.createVerticalGlue());
        westPanel.add(zoomInBtn);
        westPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        westPanel.add(zoomOutBtn);
        westPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        westPanel.add(resetBtn);
        westPanel.add(Box.createVerticalGlue());
        
        add(westPanel, BorderLayout.WEST);
    }

    private void createCenterPanel() {
        gridPanel = new GridPanel();
        JScrollPane scrollPane = new JScrollPane(gridPanel);
        scrollPane.setPreferredSize(new Dimension(800, 600));
        add(scrollPane, BorderLayout.CENTER);
    }

    private void createSouthPanel() {
        JPanel southPanel = new JPanel(new FlowLayout());
        southPanel.setBackground(new Color(255, 245, 243));
        southPanel.setPreferredSize(new Dimension(50, 80));

        JButton fileButton = createFileButton();
        depthField = createDepthField();
        rowField = createRowField();
        JButton okButton = createOkButton();
        statusLabel = new JLabel("Ready");
        statusLabel.setForeground(new Color(70, 130, 180));

        southPanel.add(fileButton);
        southPanel.add(new JLabel("Depth:"));
        southPanel.add(depthField);
        southPanel.add(new JLabel("Row:"));
        southPanel.add(rowField);
        southPanel.add(okButton);
        southPanel.add(Box.createHorizontalStrut(20));
        southPanel.add(statusLabel);

        add(southPanel, BorderLayout.SOUTH);
    }
    private JTextField createRowField() {
        JTextField field = new JTextField("0", 5);
        field.setHorizontalAlignment(JTextField.CENTER);
        field.setPreferredSize(new Dimension(50, 30));
        return field;
    }

    private JButton createFileButton() {
        JButton fileButton = new JButton("Load Data");
        fileButton.setPreferredSize(new Dimension(100, 35));
        fileButton.setBackground(new Color(70, 130, 180));
        fileButton.setForeground(Color.WHITE);
        fileButton.setFocusPainted(false);
        
        fileButton.addActionListener(e -> loadDataFile());
        return fileButton;
    }

    private JTextField createDepthField() {
        depthField = new JTextField("200", 10);
        depthField.setHorizontalAlignment(JTextField.CENTER);
        depthField.setPreferredSize(new Dimension(100, 30));
        return depthField;
    }

    private JButton createOkButton() {
        JButton okButton = new JButton("Apply");
        okButton.setPreferredSize(new Dimension(80, 35));
        okButton.setBackground(new Color(160, 231, 229));
        okButton.setForeground(Color.BLACK);
        okButton.setFocusPainted(false);
        
        okButton.addActionListener(e -> applyDepthChange());
        return okButton;
    }

    private void createEastPanel() {
        JPanel eastPanel = new JPanel();
        eastPanel.setLayout(new BoxLayout(eastPanel, BoxLayout.Y_AXIS));
        eastPanel.setPreferredSize(new Dimension(220, 20));
        eastPanel.setBackground(new Color(255, 245, 243));
        eastPanel.setBorder(BorderFactory.createTitledBorder("Legend"));

        // Title
        JLabel legendTitle = new JLabel("Gas Density Gradient");
        legendTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        legendTitle.setFont(new Font("Arial", Font.BOLD, 14));
        eastPanel.add(legendTitle);
        eastPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Gradient legend
        JPanel gradientPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                for (int i = 0; i < 100; i++) {
                    g.setColor(GridPanel.getGradientColor(i));
                    g.fillRect(i * 2, 0, 2, 20);
                }
            }
        };
        gradientPanel.setPreferredSize(new Dimension(200, 20));
        gradientPanel.setMaximumSize(new Dimension(200, 20));
        gradientPanel.setBackground(new Color(255, 245, 243));
        eastPanel.add(gradientPanel);
        JPanel gradLabelPanel = new JPanel(new BorderLayout());
        gradLabelPanel.setMaximumSize(new Dimension(200, 15));
        gradLabelPanel.setBackground(new Color(255, 245, 243));
        gradLabelPanel.add(new JLabel("0%"), BorderLayout.WEST);
        gradLabelPanel.add(new JLabel("100%"), BorderLayout.EAST);
        eastPanel.add(gradLabelPanel);

        eastPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Statistics panel
        JPanel statsPanel = new JPanel();
        statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Statistics"));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setMaximumSize(new Dimension(200, 150));

        avgLabel = new JLabel();
        maxLabel = new JLabel();
        minLabel = new JLabel();
        sumLabel = new JLabel();
        fileLabel = new JLabel();
        avgLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        maxLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        minLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        sumLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        fileLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        statsPanel.add(avgLabel);
        statsPanel.add(maxLabel);
        statsPanel.add(minLabel);
        statsPanel.add(sumLabel);
        statsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        statsPanel.add(fileLabel);

        eastPanel.add(statsPanel);

        add(eastPanel, BorderLayout.EAST);
        updateStatistics();
    }
    private void updateStatistics() {
        updateStatisticsForRow(-1);
    }

    private void updateStatisticsForRow(int rowIdx) {
        double sum = 0, min = Double.MAX_VALUE, max = Double.MIN_VALUE;
        int count = 0;
        boolean isRow = (rowIdx >= 0 && rowIdx < ROWS);
        if (isRow) {
            for (int j = 0; j < COLS; j++) {
                double v = gasData[rowIdx][j];
                sum += v;
                if (v < min) min = v;
                if (v > max) max = v;
                count++;
            }
        } else {
            for (int i = 0; i < ROWS; i++) {
                for (int j = 0; j < COLS; j++) {
                    double v = gasData[i][j];
                    sum += v;
                    if (v < min) min = v;
                    if (v > max) max = v;
                    count++;
                }
            }
        }
        double avg = count > 0 ? sum / count : 0;
        String prefix = isRow ? String.format("(Row %d)", rowIdx) : "(All)";
        avgLabel.setText(String.format("%s Average: %.1f%%", prefix, avg));
        maxLabel.setText(String.format("%s Maximum: %.1f%%", prefix, max));
        minLabel.setText(String.format("%s Minimum: %.1f%%", prefix, min));
        sumLabel.setText(String.format("%s Total: %.1f%%", prefix, sum));
        fileLabel.setText(String.format("Source: %s", loadedFileName));
    }

    private JPanel createLegendItem(String text, Color color, String description) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT));
        item.setMaximumSize(new Dimension(200, 40));
        item.setBackground(new Color(255, 245, 243));
        
        JPanel colorBox = new JPanel();
        colorBox.setBackground(color);
        colorBox.setPreferredSize(new Dimension(20, 20));
        colorBox.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.PLAIN, 12));
        
        item.add(colorBox);
        item.add(label);
        
        return item;
    }

    private void loadDataFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Data files", "txt", "csv", "dat"));
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            statusLabel.setText("Loading: " + selectedFile.getName());
            loadedFileName = selectedFile.getName();
            // Simple loader: expects whitespace or comma separated values, one row per line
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
                updateStatistics();
                gridPanel.repaint();
            } catch (IOException ex) {
                statusLabel.setText("Load failed: " + ex.getMessage());
            }
        }
    }

    private void applyDepthChange() {
        try {
            double depth = Double.parseDouble(depthField.getText());
            String rowText = rowField.getText().trim();
            int rowIdx = -1;
            if (!rowText.isEmpty()) {
                try {
                    rowIdx = Integer.parseInt(rowText);
                } catch (NumberFormatException ex) {
                    rowIdx = -2; // invalid
                }
            }
            if (rowIdx >= 0 && rowIdx < ROWS) {
                statusLabel.setText("Applied depth: " + depth + " meters, Row: " + rowIdx);
                updateStatisticsForRow(rowIdx);
            } else if (rowIdx == -1 || rowText.isEmpty()) {
                statusLabel.setText("Applied depth: " + depth + " meters (All Rows)");
                updateStatisticsForRow(-1);
            } else {
                JOptionPane.showMessageDialog(this, "Row index must be 0-" + (ROWS-1) + " or leave blank for all rows", "Invalid Row", JOptionPane.ERROR_MESSAGE);
                return;
            }
            gridPanel.repaint();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for depth", 
                                        "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Custom panel for drawing the grid
    class GridPanel extends JPanel {
        private static final int CELL_SIZE = 25;
        private static final int MARGIN = 30;

        public GridPanel() {
            setPreferredSize(new Dimension(
                COLS * CELL_SIZE + 2 * MARGIN,
                ROWS * CELL_SIZE + 2 * MARGIN
            ));
            setBackground(Color.WHITE);
            
            // Add mouse listener for cell selection
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int col = (e.getX() - MARGIN) / CELL_SIZE;
                    int row = (e.getY() - MARGIN) / CELL_SIZE;
                    
                    if (row >= 0 && row < ROWS && col >= 0 && col < COLS) {
                        double value = gasData[row][col];
                        statusLabel.setText(String.format("Cell [%d,%d]: %.1f%%", row, col, value));
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Draw filled cells with colors based on data
            for (int row = 0; row < ROWS; row++) {
                for (int col = 0; col < COLS; col++) {
                    int x = MARGIN + col * CELL_SIZE;
                    int y = MARGIN + row * CELL_SIZE;
                    
                    // Determine color based on gas density value
                    Color cellColor = getColorForValue(gasData[row][col]);
                    g2d.setColor(cellColor);
                    g2d.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                    
                    // Draw cell border
                    g2d.setColor(Color.GRAY);
                    g2d.drawRect(x, y, CELL_SIZE, CELL_SIZE);
                }
            }
            
            // Draw grid labels
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Arial", Font.PLAIN, 10));
            
            // Column labels
            for (int col = 0; col < COLS; col++) {
                if (col % 5 == 0) { // Show every 5th label to avoid crowding
                    int x = MARGIN + col * CELL_SIZE + CELL_SIZE / 2;
                    g2d.drawString(String.valueOf(col), x - 5, MARGIN - 5);
                }
            }
            
            // Row labels
            for (int row = 0; row < ROWS; row++) {
                if (row % 5 == 0) {
                    int y = MARGIN + row * CELL_SIZE + CELL_SIZE / 2;
                    g2d.drawString(String.valueOf(row), 5, y + 3);
                }
            }
        }

        private Color getColorForValue(double value) {
            // Clamp value between 0 and 100
            int v = (int)Math.max(0, Math.min(100, value));
            return getGradientColor(v);
        }

        // Static for use in legend
        public static Color getGradientColor(int value) {
            // 0-100: blue (low) -> green -> yellow -> red (high)
            float ratio = value / 100f;
            if (ratio < 0.33f) {
                // Blue to Green
                float t = ratio / 0.33f;
                int r = (int)(0   + t * (0   - 0));
                int g = (int)(128 + t * (255 - 128));
                int b = (int)(255 + t * (0   - 255));
                return new Color(r, g, b);
            } else if (ratio < 0.66f) {
                // Green to Yellow
                float t = (ratio - 0.33f) / 0.33f;
                int r = (int)(0   + t * (255 - 0));
                int g = 255;
                int b = 0;
                return new Color(r, g, b);
            } else {
                // Yellow to Red
                float t = (ratio - 0.66f) / 0.34f;
                int r = 255;
                int g = (int)(255 - t * 255);
                int b = 0;
                return new Color(r, g, b);
            }
        }
    }
}