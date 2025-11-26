import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Random;

public class GamePanel extends JPanel {
    
    private JPanel mainContainer;
    private CardLayout cardLayout;

    // Data
    private ArrayList<Point> nodeLocations = new ArrayList<>();
    private ArrayList<Wormhole> wormholes = new ArrayList<>();
    private int p1Pos = 0, p2Pos = 0, currentPlayer = 1;
    private Point2D.Float p1SmoothPos = new Point2D.Float(-1, -1);
    private Point2D.Float p2SmoothPos = new Point2D.Float(-1, -1);
    private Random rand = new Random();

    // Animasi Vars
    private float animationAngle = 0;
    private float pulseScale = 1.0f;
    private boolean pulseGrowing = true;

    // GUI
    private JLabel statusLabel, turnLabel;
    private JButton rollButton;
    private DicePanel diceVisual;

    public GamePanel(JPanel mainContainer, CardLayout cardLayout) {
        this.mainContainer = mainContainer;
        this.cardLayout = cardLayout;
        setLayout(null);

        setupUI();

        Timer ambientTimer = new Timer(50, e -> {
            animationAngle += 0.15f;
            if (animationAngle > Math.PI * 2) animationAngle = 0;

            if (pulseGrowing) {
                pulseScale += 0.02f;
                if (pulseScale > 1.2f) pulseGrowing = false;
            } else {
                pulseScale -= 0.02f;
                if (pulseScale < 0.9f) pulseGrowing = true;
            }
            repaint();
        });
        ambientTimer.start();
    }

    private void setupUI() {
        JButton backBtn = new JButton("<< MENU");
        backBtn.setBounds(20, 20, 100, 40);
        backBtn.setBackground(Color.DARK_GRAY);
        backBtn.setForeground(Color.WHITE);
        backBtn.addActionListener(e -> {
            SoundManager.stopBGM(); 
            cardLayout.show(mainContainer, "MENU");
        });
        add(backBtn);

        JPanel controlPanel = new JPanel(new BorderLayout());
        controlPanel.setBounds(200, 750, 600, 100);
        controlPanel.setOpaque(false);

        JPanel infoPanel = new JPanel(new GridLayout(2, 1));
        infoPanel.setOpaque(false);
        turnLabel = new JLabel("GILIRAN: PLAYER 1");
        turnLabel.setFont(new Font("Arial", Font.BOLD, 20));
        turnLabel.setForeground(Color.CYAN);
        statusLabel = new JLabel("Posisi: START");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        statusLabel.setForeground(Color.WHITE);
        infoPanel.add(turnLabel);
        infoPanel.add(statusLabel);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        actionPanel.setOpaque(false);
        diceVisual = new DicePanel();
        rollButton = new JButton("ROLL DICE");
        rollButton.setFont(new Font("Arial", Font.BOLD, 18));
        rollButton.setBackground(new Color(255, 69, 0));
        rollButton.setForeground(Color.WHITE);
        rollButton.addActionListener(e -> playTurn());
        
        actionPanel.add(diceVisual);
        actionPanel.add(rollButton);
        controlPanel.add(infoPanel, BorderLayout.CENTER);
        controlPanel.add(actionPanel, BorderLayout.EAST);
        add(controlPanel);
    }

    public void initGame() {
        p1Pos = 0; p2Pos = 0;
        p1SmoothPos.setLocation(-1, -1);
        p2SmoothPos.setLocation(-1, -1);
        currentPlayer = 1;
        updateTurnLabel();
        statusLabel.setText("Posisi: START");
        rollButton.setEnabled(true);
        rollButton.setBackground(new Color(255, 69, 0));
        diceVisual.reset();
        
        SoundManager.resumeBGM();
        setupStaticWormholes(); // Panggil setup wormhole statis
        repaint();
    }

    // --- 5 BLACK HOLES 
    private void setupStaticWormholes() {
        wormholes.clear();
        
        wormholes.add(new Wormhole(12, 5));   // Lubang 1: Node 13 -> 6 
        wormholes.add(new Wormhole(25, 40));  // Lubang 2: Node 26 -> 41 
        wormholes.add(new Wormhole(38, 20));  // Lubang 3: Node 39 -> 21 
        wormholes.add(new Wormhole(50, 58));  // Lubang 4: Node 51 -> 59 
        wormholes.add(new Wormhole(60, 15));  // Lubang 5: Node 61 -> 16 
    }

    private void updateTurnLabel() {
        if (currentPlayer == 1) {
            turnLabel.setText("GILIRAN: PLAYER 1");
            turnLabel.setForeground(Color.CYAN);
        } else {
            turnLabel.setText("GILIRAN: PLAYER 2");
            turnLabel.setForeground(Color.MAGENTA);
        }
    }

    private void playTurn() {
        rollButton.setEnabled(false);
        statusLabel.setText("Rolling...");
        Timer rollTimer = new Timer(50, null);
        final int[] tick = {0};
        rollTimer.addActionListener(e -> {
            tick[0]++;
            int fakeDice = rand.nextInt(6) + 1;
            boolean fakeColor = rand.nextBoolean(); 
            diceVisual.setDice(fakeDice, fakeColor ? Color.GREEN : Color.RED);
            diceVisual.repaint();
            if (tick[0] > 15) {
                rollTimer.stop();
                finalizeTurnResult();
            }
        });
        rollTimer.start();
    }

    private void finalizeTurnResult() {
        int diceValue = rand.nextInt(6) + 1;
        boolean isGreen = rand.nextDouble() < 0.70; 

        Color resultColor = isGreen ? Color.GREEN : Color.RED;
        diceVisual.setDice(diceValue, resultColor);
        diceVisual.repaint();
        
        int totalSteps = isGreen ? diceValue : -diceValue;
        String colorText = isGreen ? "(MAJU)" : "(MUNDUR)";
        
        statusLabel.setText("P" + currentPlayer + " Moves: " + diceValue + " " + colorText);
        statusLabel.setForeground(resultColor);
        
        processStepMovement(Math.abs(totalSteps), (totalSteps > 0) ? 1 : -1, diceValue);
    }

    private void processStepMovement(int remainingSteps, int direction, int originalDiceFace) {
        if (remainingSteps <= 0) {
            checkPostMovementEvents(originalDiceFace);
            return;
        }
        int currentIntPos = (currentPlayer == 1) ? p1Pos : p2Pos;
        int nextIntPos = currentIntPos + direction;
        
        if (nextIntPos < 0 || nextIntPos > 63) {
            processStepMovement(remainingSteps - 1, direction, originalDiceFace);
            return;
        }
        
        if (currentPlayer == 1) p1Pos = nextIntPos; else p2Pos = nextIntPos;
        smoothTransitionToNode(nextIntPos, () -> processStepMovement(remainingSteps - 1, direction, originalDiceFace));
    }

    private void smoothTransitionToNode(int targetNodeIdx, Runnable onComplete) {
        Point targetPoint = nodeLocations.get(targetNodeIdx);
        Point2D.Float currentSmoothPos = (currentPlayer == 1) ? p1SmoothPos : p2SmoothPos;
        final float startX = currentSmoothPos.x;
        final float startY = currentSmoothPos.y;
        final float targetX = targetPoint.x;
        final float targetY = targetPoint.y;
        Timer smoothTimer = new Timer(15, null);
        final long startTime = System.currentTimeMillis();
        final long duration = 300;
        smoothTimer.addActionListener(e -> {
            long elapsed = System.currentTimeMillis() - startTime;
            float progress = (float) elapsed / duration;
            if (progress >= 1.0f) {
                progress = 1.0f;
                smoothTimer.stop();
                currentSmoothPos.setLocation(targetX, targetY);
                repaint();
                onComplete.run();
            } else {
                float newX = startX + (targetX - startX) * progress;
                float newY = startY + (targetY - startY) * progress;
                currentSmoothPos.setLocation(newX, newY);
                repaint();
            }
        });
        smoothTimer.start();
    }

    private void checkPostMovementEvents(int diceFace) {
        int currentPos = (currentPlayer == 1) ? p1Pos : p2Pos;
        if (currentPos >= 63) {
            SoundManager.stopBGM();
            SoundManager.playSound("win.wav");
            JOptionPane.showMessageDialog(this, "GAME OVER!\nPlayer " + currentPlayer + " MENANG!");
            statusLabel.setText("WINNER: PLAYER " + currentPlayer);
            return;
        }
        boolean teleported = false;
        for (Wormhole w : wormholes) {
            if (currentPos == w.start) {
                SoundManager.playSound("teleport.wav");
                JOptionPane.showMessageDialog(this, "TERHISAP BLACK HOLE! Pindah ke " + (w.end + 1));
                if (currentPlayer == 1) p1Pos = w.end; else p2Pos = w.end;
                Point dest = nodeLocations.get(w.end);
                if(currentPlayer == 1) p1SmoothPos.setLocation(dest.x, dest.y);
                else p2SmoothPos.setLocation(dest.x, dest.y);
                repaint();
                teleported = true;
                break;
            }
        }
        
        if (diceFace == 5) {
            if(!teleported) JOptionPane.showMessageDialog(this, "ANGKA 5! EXTRA TURN!");
            rollButton.setEnabled(true);
        } else {
            currentPlayer = (currentPlayer == 1) ? 2 : 1;
            updateTurnLabel();
            rollButton.setEnabled(true);
            rollButton.setBackground(new Color(255, 69, 0));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        GradientPaint bg = new GradientPaint(0, 0, new Color(5, 5, 20), getWidth(), getHeight(), new Color(20, 10, 40));
        g2d.setPaint(bg);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        calculateEllipticalSpiral(getWidth() / 2, getHeight() / 2);

        if (!nodeLocations.isEmpty()) {
            Point start = nodeLocations.get(0);
            if (p1SmoothPos.x == -1) p1SmoothPos.setLocation(start.x, start.y);
            if (p2SmoothPos.x == -1) p2SmoothPos.setLocation(start.x, start.y);
        }

        if (nodeLocations.size() > 1) {
            g2d.setColor(new Color(100, 100, 255, 50));
            g2d.setStroke(new BasicStroke(16, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            drawPath(g2d);
            g2d.setColor(new Color(200, 200, 255));
            g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            drawPath(g2d);
        }

        for (Wormhole w : wormholes) drawBlackHoleConnection(g2d, w.start, w.end);

        int nodeSize = 32;
        for (int i = 0; i < nodeLocations.size(); i++) {
            Point p = nodeLocations.get(i);
            int x = p.x - (nodeSize / 2); int y = p.y - (nodeSize / 2);
            boolean isBHStart = false; boolean isBHEnd = false;
            for (Wormhole w : wormholes) {
                if (w.start == i) isBHStart = true; if (w.end == i) isBHEnd = true;
            }
            if (isBHStart) drawAnimatedBlackHole(g2d, x, y, nodeSize);
            else if (isBHEnd) drawAnimatedWhiteHole(g2d, x, y, nodeSize);
            else {
                Color baseColor;
                if (i == 0) baseColor = Color.GREEN; else if (i == 63) baseColor = Color.RED;
                else if (i % 2 == 0) baseColor = new Color(70, 130, 255); else baseColor = new Color(150, 50, 255);
                RadialGradientPaint rgp = new RadialGradientPaint(new Point2D.Float(x + 8, y + 8), nodeSize, new float[]{0.0f, 1.0f}, new Color[]{Color.WHITE, baseColor});
                g2d.setPaint(rgp);
                g2d.fillOval(x, y, nodeSize, nodeSize);
                g2d.setColor(new Color(255, 255, 255, 100)); g2d.setStroke(new BasicStroke(1)); g2d.drawOval(x, y, nodeSize, nodeSize);
                g2d.setColor(Color.BLACK); g2d.setFont(new Font("SansSerif", Font.BOLD, 10));
                String num = String.valueOf(i + 1);
                FontMetrics fm = g2d.getFontMetrics();
                g2d.drawString(num, p.x - (fm.stringWidth(num)/2), p.y + (fm.getAscent()/2) - 2);
            }
        }

        if (!nodeLocations.isEmpty()) {
            int offset1 = (Math.abs(p1Pos - p2Pos) < 1) ? -12 : 0;
            drawUFO(g2d, (int)p1SmoothPos.x + offset1, (int)p1SmoothPos.y, Color.CYAN, "P1");
            int offset2 = (Math.abs(p1Pos - p2Pos) < 1) ? 12 : 0;
            drawUFO(g2d, (int)p2SmoothPos.x + offset2, (int)p2SmoothPos.y, Color.MAGENTA, "P2");
        }
    }

    private void calculateEllipticalSpiral(int centerX, int centerY) {
        nodeLocations.clear();
        int totalNodes = 64;
        double maxRadiusX = getWidth() / 2.0 - 100;
        double maxRadiusY = getHeight() / 2.0 - 100;
        double minRadius = 90;
        double totalRotations = 3.2 * (2 * Math.PI);
        for (int i = 0; i < totalNodes; i++) {
            double t = (double) i / (totalNodes - 1);
            double currentRadiusX = maxRadiusX - (t * (maxRadiusX - minRadius));
            double currentRadiusY = maxRadiusY - (t * (maxRadiusY - minRadius));
            double angle = t * totalRotations; angle -= Math.PI / 2;
            int x = centerX + (int) (currentRadiusX * Math.cos(angle));
            int y = centerY + (int) (currentRadiusY * Math.sin(angle));
            nodeLocations.add(new Point(x, y));
        }
    }

    private void drawPath(Graphics2D g2d) {
        for (int i = 0; i < nodeLocations.size() - 1; i++) {
            Point p1 = nodeLocations.get(i); Point p2 = nodeLocations.get(i + 1);
            g2d.drawLine(p1.x, p1.y, p2.x, p2.y);
        }
    }

    private void drawBlackHoleConnection(Graphics2D g2d, int startIdx, int endIdx) {
        Point p1 = nodeLocations.get(startIdx); Point p2 = nodeLocations.get(endIdx);
        g2d.setColor(new Color(148, 0, 211, 80));
        Stroke dashed = new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5, 5}, 0);
        g2d.setStroke(dashed);
        g2d.drawLine(p1.x, p1.y, p2.x, p2.y);
    }

    private void drawAnimatedBlackHole(Graphics2D g2d, int x, int y, int size) {
        int cx = x + size / 2; int cy = y + size / 2;
        AffineTransform old = g2d.getTransform();
        g2d.setColor(Color.BLACK); g2d.fillOval(x - 5, y - 5, size + 10, size + 10);
        g2d.rotate(animationAngle, cx, cy);
        g2d.setColor(new Color(138, 43, 226)); g2d.setStroke(new BasicStroke(3));
        g2d.drawArc(x, y, size, size, 0, 120); g2d.drawArc(x + 5, y + 5, size - 10, size - 10, 180, 120);
        g2d.setTransform(old);
    }

    private void drawAnimatedWhiteHole(Graphics2D g2d, int x, int y, int size) {
        int cx = x + size / 2; int cy = y + size / 2;
        int pulseSize = (int) (size * pulseScale); int offset = (pulseSize - size) / 2;
        g2d.setColor(new Color(255, 215, 0, 200)); g2d.fillOval(x - offset, y - offset, pulseSize, pulseSize);
        g2d.setColor(Color.WHITE); g2d.fillOval(x + 5, y + 5, size - 10, size - 10);
    }

    private void drawUFO(Graphics2D g2d, int x, int y, Color color, String label) {
        g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 100));
        g2d.fillOval(x - 20, y - 20, 40, 40);
        g2d.setColor(Color.WHITE); g2d.fillOval(x - 12, y - 12, 24, 24);
        g2d.setColor(color); g2d.fillOval(x - 8, y - 8, 16, 16);
        g2d.setColor(Color.BLACK); g2d.setStroke(new BasicStroke(2)); g2d.drawOval(x - 12, y - 12, 24, 24);
        g2d.setColor(Color.WHITE); g2d.setFont(new Font("Arial", Font.BOLD, 12)); g2d.drawString(label, x - 8, y - 15);
    }
}