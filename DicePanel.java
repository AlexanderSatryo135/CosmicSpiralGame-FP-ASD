import javax.swing.*;
import java.awt.*;

public class DicePanel extends JPanel {
    private int value = 1;
    private Color color = Color.GRAY;
    private boolean show = false;

    public DicePanel() {
        setPreferredSize(new Dimension(60, 60));
        setOpaque(false);
    }

    public void setDice(int val, Color c) {
        this.value = val;
        this.color = c;
        this.show = true;
    }

    public void reset() {
        show = false;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (!show) return;

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Kotak Dadu
        g2d.setColor(color);
        g2d.fillRoundRect(5, 5, 50, 50, 15, 15);
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(5, 5, 50, 50, 15, 15);

        // Titik Dadu (Pip)
        g2d.setColor(Color.WHITE);
        int dotSize = 8;
        Point[] p = {
            new Point(15, 15), new Point(45, 15),
            new Point(15, 30), new Point(30, 30), new Point(45, 30),
            new Point(15, 45), new Point(45, 45)
        };

        if (value % 2 != 0) fillDot(g2d, p[3], dotSize);
        if (value > 1) { fillDot(g2d, p[0], dotSize); fillDot(g2d, p[6], dotSize); }
        if (value > 3) { fillDot(g2d, p[1], dotSize); fillDot(g2d, p[5], dotSize); }
        if (value == 6) { fillDot(g2d, p[2], dotSize); fillDot(g2d, p[4], dotSize); }
    }

    private void fillDot(Graphics2D g2d, Point p, int s) {
        g2d.fillOval(p.x - s/2, p.y - s/2, s, s);
    }
}