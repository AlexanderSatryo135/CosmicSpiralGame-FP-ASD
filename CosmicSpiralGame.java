import javax.swing.*;
import java.awt.*;

// Class ini sekarang menjadi JFrame utama
public class CosmicSpiralGame extends JFrame {

    private JPanel mainContainer;
    private CardLayout cardLayout;
    private GamePanel gamePanel;
    private MenuPanel menuPanel;

    public CosmicSpiralGame() {
        setTitle("Cosmic Spiral - Ultimate Game");
        setSize(1000, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Setup Layout Halaman
        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);

        // Inisialisasi GamePanel dulu karena Menu butuh akses ke sana
        gamePanel = new GamePanel(mainContainer, cardLayout);
        
        // Inisialisasi MenuPanel
        menuPanel = new MenuPanel(mainContainer, cardLayout, gamePanel);

        // Masukkan ke Container
        mainContainer.add(menuPanel, "MENU");
        mainContainer.add(gamePanel, "GAME");

        add(mainContainer);
        
        // Tampilkan Menu Awal
        cardLayout.show(mainContainer, "MENU");

        // Mulai Musik
        SoundManager.playBGM("bgm.wav");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Jalankan Class ini sendiri
            new CosmicSpiralGame().setVisible(true);
        });
    }
}