import javax.swing.*;
import java.awt.*;

public class MenuPanel extends JPanel {
    private JPanel mainContainer;
    private CardLayout cardLayout;
    private GamePanel gamePanel; // Referensi ke game panel untuk initGame

    public MenuPanel(JPanel mainContainer, CardLayout cardLayout, GamePanel gamePanel) {
        this.mainContainer = mainContainer;
        this.cardLayout = cardLayout;
        this.gamePanel = gamePanel;

        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.gridx = 0; gbc.gridy = 0;

        JLabel title = new JLabel("COSMIC SPIRAL");
        title.setFont(new Font("SansSerif", Font.BOLD, 60));
        title.setForeground(new Color(0, 255, 255)); 
        add(title, gbc);

        gbc.gridy++;
        JLabel subTitle = new JLabel("Space Adventure Board Game");
        subTitle.setFont(new Font("SansSerif", Font.PLAIN, 20));
        subTitle.setForeground(Color.WHITE);
        add(subTitle, gbc);

        gbc.gridy++;
        JButton startBtn = createStyledButton("START BATTLE", new Color(0, 150, 255));
        startBtn.addActionListener(e -> {
            gamePanel.initGame(); // Reset game baru
            cardLayout.show(mainContainer, "GAME");
        });
        add(startBtn, gbc);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        GradientPaint gp = new GradientPaint(0, 0, new Color(10, 10, 30), 
                                             getWidth(), getHeight(), new Color(50, 0, 50));
        g2d.setPaint(gp);
        g2d.fillRect(0, 0, getWidth(), getHeight());
    }

    private JButton createStyledButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 18));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(250, 60));
        btn.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}