import javax.swing.*;
import java.awt.*;

public class MenuPanel extends JPanel {
    private JPanel mainContainer;
    private CardLayout cardLayout;
    private GamePanel gamePanel;

    public MenuPanel(JPanel mainContainer, CardLayout cardLayout, GamePanel gamePanel) {
        this.mainContainer = mainContainer;
        this.cardLayout = cardLayout;
        this.gamePanel = gamePanel;

        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 20, 15, 20);
        gbc.gridx = 0; gbc.gridy = 0;

        JLabel title = new JLabel("COSMIC SPIRAL");
        title.setFont(new Font("SansSerif", Font.BOLD, 60));
        title.setForeground(new Color(0, 255, 255)); 
        add(title, gbc);

        gbc.gridy++;
        JLabel subTitle = new JLabel("Choose Game Mode");
        subTitle.setFont(new Font("SansSerif", Font.PLAIN, 24));
        subTitle.setForeground(Color.WHITE);
        add(subTitle, gbc);

        gbc.gridy++;
        JButton btn1P = createStyledButton("1 PLAYER (SOLO RUN)", new Color(34, 139, 34)); // Hijau
        btn1P.addActionListener(e -> {
            gamePanel.startGame(true); 
            cardLayout.show(mainContainer, "GAME");
        });
        add(btn1P, gbc);

        gbc.gridy++;
        JButton btn2P = createStyledButton("2 PLAYERS (VERSUS)", new Color(0, 150, 255)); // Biru
        btn2P.addActionListener(e -> {
            gamePanel.startGame(false); 
            cardLayout.show(mainContainer, "GAME");
        });
        add(btn2P, gbc);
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
        btn.setPreferredSize(new Dimension(300, 60));
        btn.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}