import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class ZombieInvasion extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private MenuScreen menuScreen;
    private GamePanel gamePanel;
    private GameOverScreen gameOverScreen;
    
    public ZombieInvasion() {
        setTitle("Zombie Invasion");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        
        menuScreen = new MenuScreen(this);
        gamePanel = new GamePanel(this);
        gameOverScreen = new GameOverScreen(this);
        
        mainPanel.add(menuScreen, "Menu");
        mainPanel.add(gamePanel, "Game");
        mainPanel.add(gameOverScreen, "GameOver");
        
        add(mainPanel);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    public void showGame() {
        gamePanel.startGame();
        cardLayout.show(mainPanel, "Game");
        gamePanel.requestFocusInWindow();
    }
    
    public void showGameOver(int score) {
        gameOverScreen.setScore(score);
        cardLayout.show(mainPanel, "GameOver");
    }
    
    public void showMenu() {
        cardLayout.show(mainPanel, "Menu");
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(ZombieInvasion::new);
    }
}

class MenuScreen extends JPanel {
    private ZombieInvasion parent;
    
    public MenuScreen(ZombieInvasion parent) {
        this.parent = parent;
        setPreferredSize(new Dimension(800, 600));
        setBackground(Color.BLACK);
        setLayout(new BorderLayout());
        
        JLabel title = new JLabel("ZOMBIE INVASION", SwingConstants.CENTER);
        title.setForeground(Color.RED);
        title.setFont(new Font("Arial", Font.BOLD, 48));
        
        JButton startButton = new JButton("START GAME");
        startButton.setFont(new Font("Arial", Font.BOLD, 24));
        startButton.addActionListener(e -> parent.showGame());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.BLACK);
        buttonPanel.add(startButton);
        
        add(title, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
}

class GamePanel extends JPanel implements ActionListener, KeyListener {
    private ZombieInvasion parent;
    private Timer timer;
    private Soldier soldier;
    private ArrayList<Zombie> zombies;
    private ArrayList<Bullet> bullets;
    private Random random;
    private int score;
    private boolean gameRunning;
    
    private int zombieSpawnDelay = 1000; // milliseconds
    private long lastZombieSpawn;
    
    public GamePanel(ZombieInvasion parent) {
        this.parent = parent;
        setPreferredSize(new Dimension(800, 600));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);
        
        soldier = new Soldier(375, 500);
        zombies = new ArrayList<>();
        bullets = new ArrayList<>();
        random = new Random();
        score = 0;
        
        timer = new Timer(16, this); // ~60 FPS
        lastZombieSpawn = System.currentTimeMillis();
    }
    
    public void startGame() {
        soldier = new Soldier(375, 500);
        zombies.clear();
        bullets.clear();
        score = 0;
        gameRunning = true;
        timer.start();
        lastZombieSpawn = System.currentTimeMillis();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        // Draw soldier
        g.setColor(Color.GREEN);
        g.fillRect(soldier.x, soldier.y, soldier.width, soldier.height);
        
        // Draw bullets
        g.setColor(Color.YELLOW);
        for (Bullet bullet : bullets) {
            g.fillRect(bullet.x, bullet.y, bullet.width, bullet.height);
        }
        
        // Draw zombies
        g.setColor(new Color(100, 100, 100));
        for (Zombie zombie : zombies) {
            g.fillRect(zombie.x, zombie.y, zombie.width, zombie.height);
        }
        
        // Draw score
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Score: " + score, 10, 20);
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameRunning) return;
        
        // Spawn zombies
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastZombieSpawn > zombieSpawnDelay) {
            spawnZombie();
            lastZombieSpawn = currentTime;
            // Make game harder over time
            zombieSpawnDelay = Math.max(200, zombieSpawnDelay - 5);
        }
        
        // Update bullets
        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet bullet = bullets.get(i);
            bullet.y -= 10;
            
            // Remove bullets that go off screen
            if (bullet.y < 0) {
                bullets.remove(i);
                continue;
            }
            
            // Check for collisions with zombies
            for (int j = zombies.size() - 1; j >= 0; j--) {
                Zombie zombie = zombies.get(j);
                if (bullet.collidesWith(zombie)) {
                    zombies.remove(j);
                    bullets.remove(i);
                    score += 10;
                    break;
                }
            }
        }
        
        // Update zombies
        for (int i = zombies.size() - 1; i >= 0; i--) {
            Zombie zombie = zombies.get(i);
            zombie.y += zombie.speed;
            
            // Check if zombie reached the bottom
            if (zombie.y > getHeight()) {
                zombies.remove(i);
                gameOver();
                break;
            }
            
            // Check for collision with soldier
            if (zombie.collidesWith(soldier)) {
                gameOver();
                break;
            }
        }
        
        repaint();
    }
    
    private void spawnZombie() {
        int x = random.nextInt(getWidth() - 30);
        int speed = 2 + score / 200; // Increase speed with score
        zombies.add(new Zombie(x, 0, speed));
    }
    
    private void gameOver() {
        gameRunning = false;
        timer.stop();
        parent.showGameOver(score);
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        
        if (key == KeyEvent.VK_LEFT && soldier.x > 0) {
            soldier.x -= 10;
        }
        
        if (key == KeyEvent.VK_RIGHT && soldier.x < getWidth() - soldier.width) {
            soldier.x += 10;
        }
        
        if (key == KeyEvent.VK_SPACE) {
            bullets.add(new Bullet(soldier.x + soldier.width/2 - 2, soldier.y));
        }
    }
    
    @Override
    public void keyReleased(KeyEvent e) {}
    
    @Override
    public void keyTyped(KeyEvent e) {}
}

class GameOverScreen extends JPanel {
    private ZombieInvasion parent;
    private JLabel scoreLabel;
    
    public GameOverScreen(ZombieInvasion parent) {
        this.parent = parent;
        setPreferredSize(new Dimension(800, 600));
        setBackground(Color.BLACK);
        setLayout(new BorderLayout());
        
        JLabel gameOverLabel = new JLabel("GAME OVER", SwingConstants.CENTER);
        gameOverLabel.setForeground(Color.RED);
        gameOverLabel.setFont(new Font("Arial", Font.BOLD, 48));
        
        scoreLabel = new JLabel("Score: 0", SwingConstants.CENTER);
        scoreLabel.setForeground(Color.WHITE);
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 24));
        
        JButton restartButton = new JButton("RESTART");
        restartButton.setFont(new Font("Arial", Font.BOLD, 24));
        restartButton.addActionListener(e -> parent.showGame());
        
        JButton menuButton = new JButton("MAIN MENU");
        menuButton.setFont(new Font("Arial", Font.BOLD, 24));
        menuButton.addActionListener(e -> parent.showMenu());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.BLACK);
        buttonPanel.add(restartButton);
        buttonPanel.add(menuButton);
        
        JPanel centerPanel = new JPanel(new GridLayout(2, 1));
        centerPanel.setBackground(Color.BLACK);
        centerPanel.add(gameOverLabel);
        centerPanel.add(scoreLabel);
        
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    public void setScore(int score) {
        scoreLabel.setText("Score: " + score);
    }
}

class Soldier {
    int x, y;
    int width = 50, height = 50;
    
    public Soldier(int x, int y) {
        this.x = x;
        this.y = y;
    }
}

class Zombie {
    int x, y, speed;
    int width = 30, height = 30;
    
    public Zombie(int x, int y, int speed) {
        this.x = x;
        this.y = y;
        this.speed = speed;
    }
    
    public boolean collidesWith(Soldier soldier) {
        return x < soldier.x + soldier.width && 
               x + width > soldier.x && 
               y < soldier.y + soldier.height && 
               y + height > soldier.y;
    }
}

class Bullet {
    int x, y;
    int width = 4, height = 10;
    
    public Bullet(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    public boolean collidesWith(Zombie zombie) {
        return x < zombie.x + zombie.width && 
               x + width > zombie.x && 
               y < zombie.y + zombie.height && 
               y + height > zombie.y;
    }
}
