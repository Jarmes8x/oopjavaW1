import javax.swing.JPanel;
import javax.swing.JOptionPane;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GridPanel extends JPanel {
    private double[][] gasPercent;
    private double[][] baseHorizon;
    private double zoomFactor = 1.0;
    private double cellSize = 10.0;
    private double xOffset = 0.0;
    private double yOffset = 0.0;

    public GridPanel(double[][] gasPercent, double[][] baseHorizon) {
        this.gasPercent = gasPercent;
        this.baseHorizon = baseHorizon;

        // ✅ ใส่ MouseListener ไว้ภายใน constructor เท่านั้น
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int mouseX = e.getX();
                int mouseY = e.getY();

                int col = (int) ((mouseX - xOffset) / (cellSize * zoomFactor));
                int row = (int) ((mouseY - yOffset) / (cellSize * zoomFactor));

                if (row >= 0 && row < gasPercent.length && col >= 0 && col < gasPercent[0].length) {
                    double percent = gasPercent[row][col];
                    double base = baseHorizon[row][col];
                    double top = base - 200.0;

                    // คำนวณปริมาตรแก๊สจริง
                    double gasHeight = ((percent / 100.0) * (base - top));
                    double volume = 150.0 * 150.0 * gasHeight;

                    JOptionPane.showMessageDialog(
                        GridPanel.this,
                        "ตำแหน่ง (Row " + row + ", Col " + col + ")\n"
                        + "Gas Volume: " + String.format("%.2f", volume) + " m³",
                        "ข้อมูลจุดที่เลือก",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                }
            }
        });
    }
}
