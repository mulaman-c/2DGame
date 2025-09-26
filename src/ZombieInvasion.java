import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;
import java.awt.Image;
import java.awt.Graphics;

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
    private Image backgroundImage;
    private boolean backgroundLoaded = false;

    public MenuScreen(ZombieInvasion parent) {
        this.parent = parent;
        setPreferredSize(new Dimension(800, 600));
        setLayout(new BorderLayout());
        loadBackground();

        // Create a semi-transparent panel for content
        JPanel contentPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Semi-transparent dark overlay for better text readability
                g.setColor(new Color(0, 0, 0, 150));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        contentPanel.setLayout(new BorderLayout());
        contentPanel.setOpaque(false);

        JLabel title = new JLabel("ZOMBIE INVASION", SwingConstants.CENTER);
        title.setForeground(Color.RED);
        title.setFont(new Font("Arial", Font.BOLD, 48));
        title.setBorder(BorderFactory.createEmptyBorder(50, 0, 0, 0));

        JButton startButton = new JButton("START GAME");
        startButton.setFont(new Font("Arial", Font.BOLD, 24));
        startButton.setBackground(new Color(200, 0, 0));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.addActionListener(e -> parent.showGame());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 100, 0));
        buttonPanel.add(startButton);

        contentPanel.add(title, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(contentPanel, BorderLayout.CENTER);
    }

    private void loadBackground() {
        String[] backgroundPaths = {
                "menu_background.png", "background.jpg", "images/menu_bg.jpg",
                "images/background.jpg", "resources/menu_background.png"
        };

        for (String path : backgroundPaths) {
            try {
                backgroundImage = new ImageIcon(path).getImage();
                backgroundLoaded = true;
                System.out.println("Menu background loaded: " + path);
                return;
            } catch (Exception e) {
                // Try next path
            }
        }
        System.out.println("Menu background image not found, using solid color");
        backgroundLoaded = false;
        setBackground(Color.BLACK);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundLoaded && backgroundImage != null) {
            // Draw background image scaled to fit the panel
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        } else {
            // Fallback to solid color
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, getWidth(), getHeight());
        }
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

    private Image backgroundImage;
    private boolean backgroundLoaded = false;

    public GamePanel(ZombieInvasion parent) {
        this.parent = parent;
        setPreferredSize(new Dimension(800, 600));
        setFocusable(true);
        addKeyListener(this);
        loadBackground();

        soldier = new Soldier(375, 500);
        zombies = new ArrayList<>();
        bullets = new ArrayList<>();
        random = new Random();
        score = 0;

        timer = new Timer(16, this); // ~60 FPS
        lastZombieSpawn = System.currentTimeMillis();
    }

    private void loadBackground() {
        String[] backgroundPaths = {
                "game_background.png", "background2.jpg", "images/game_bg.jpg",
                "images/background2.jpg", "resources/game_background.png"
        };

        for (String path : backgroundPaths) {
            try {
                backgroundImage = new ImageIcon(path).getImage();
                backgroundLoaded = true;
                System.out.println("Game background loaded: " + path);
                return;
            } catch (Exception e) {
                // Try next path
            }
        }
        System.out.println("Game background image not found, using solid color");
        backgroundLoaded = false;
        setBackground(Color.BLACK);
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

        // Draw background
        if (backgroundLoaded && backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        } else {
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, getWidth(), getHeight());
        }

        // Draw semi-transparent overlay for better visibility
        g.setColor(new Color(0, 0, 0, 100));
        g.fillRect(0, 0, getWidth(), 60);

        // Draw soldier with image
        soldier.draw(g);

        // Draw bullets with images
        for (Bullet bullet : bullets) {
            bullet.draw(g);
        }

        // Draw zombies with images
        for (Zombie zombie : zombies) {
            zombie.draw(g);
        }

        // Draw score
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Score: " + score, 10, 20);

        // Draw controls info
        g.drawString("Use LEFT/RIGHT arrows to move, SPACE to shoot", 10, 40);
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
            bullet.move();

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
            zombie.move();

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
        zombies.add(new Zombie(x, -50, speed)); // Start above the screen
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
            soldier.x -= 20;
        }

        if (key == KeyEvent.VK_RIGHT && soldier.x < getWidth() - soldier.width) {
            soldier.x += 20;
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
    private Image backgroundImage;
    private boolean backgroundLoaded = false;

    public GameOverScreen(ZombieInvasion parent) {
        this.parent = parent;
        setPreferredSize(new Dimension(800, 600));
        setLayout(new BorderLayout());
        loadBackground();

        // Create a semi-transparent panel for content
        JPanel contentPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Semi-transparent dark overlay
                g.setColor(new Color(0, 0, 0, 180));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        contentPanel.setLayout(new BorderLayout());
        contentPanel.setOpaque(false);

        JLabel gameOverLabel = new JLabel("GAME OVER", SwingConstants.CENTER);
        gameOverLabel.setForeground(Color.RED);
        gameOverLabel.setFont(new Font("Arial", Font.BOLD, 48));
        gameOverLabel.setBorder(BorderFactory.createEmptyBorder(50, 0, 0, 0));

        scoreLabel = new JLabel("Score: 0", SwingConstants.CENTER);
        scoreLabel.setForeground(Color.WHITE);
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 24));

        JButton restartButton = new JButton("RESTART");
        restartButton.setFont(new Font("Arial", Font.BOLD, 24));
        restartButton.setBackground(new Color(200, 0, 0));
        restartButton.setForeground(Color.WHITE);
        restartButton.setFocusPainted(false);
        restartButton.addActionListener(e -> parent.showGame());

        JButton menuButton = new JButton("MAIN MENU");
        menuButton.setFont(new Font("Arial", Font.BOLD, 24));
        menuButton.setBackground(new Color(100, 100, 100));
        menuButton.setForeground(Color.WHITE);
        menuButton.setFocusPainted(false);
        menuButton.addActionListener(e -> parent.showMenu());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 100, 0));
        buttonPanel.add(restartButton);
        buttonPanel.add(menuButton);

        JPanel centerPanel = new JPanel(new GridLayout(2, 1));
        centerPanel.setOpaque(false);
        centerPanel.add(gameOverLabel);
        centerPanel.add(scoreLabel);

        contentPanel.add(centerPanel, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(contentPanel, BorderLayout.CENTER);
    }

    private void loadBackground() {
        String[] backgroundPaths = {
                "gameover_background.png", "background3.jpg", "images/gameover_bg.jpg",
                "images/background3.jpg", "resources/gameover_background.png"
        };

        for (String path : backgroundPaths) {
            try {
                backgroundImage = new ImageIcon(path).getImage();
                backgroundLoaded = true;
                System.out.println("GameOver background loaded: " + path);
                return;
            } catch (Exception e) {
                // Try next path
            }
        }
        System.out.println("GameOver background image not found, using solid color");
        backgroundLoaded = false;
        setBackground(Color.BLACK);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundLoaded && backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        } else {
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    public void setScore(int score) {
        scoreLabel.setText("Score: " + score);
    }
}

class Soldier {
    int x, y;
    int width = 70, height = 70;
    private Image soldierImage;
    private boolean imageLoaded = false;

    public Soldier(int x, int y) {
        this.x = x;
        this.y = y;
        loadImage();
    }

    public Soldier(int x, int y, String imagePath) {
        this.x = x;
        this.y = y;
        loadImage(imagePath);
    }

    private void loadImage() {
        // Try multiple possible image paths
        String[] imagePaths = {"idle player1.png", "soldier.png", "resources/player.png", "resources/soldier.png"};
        for (String path : imagePaths) {
            try {
                soldierImage = new ImageIcon(path).getImage();
                imageLoaded = true;
                System.out.println("Soldier image loaded: " + path);
                return;
            } catch (Exception e) {
                // Try next path
            }
        }
        System.out.println("Soldier image not found, using default rectangle");
        imageLoaded = false;
    }

    private void loadImage(String imagePath) {
        try {
            soldierImage = new ImageIcon(imagePath).getImage();
            imageLoaded = true;
            System.out.println("Soldier image loaded: " + imagePath);
        } catch (Exception e) {
            System.out.println("Soldier image not found: " + imagePath);
            imageLoaded = false;
        }
    }

    public void draw(Graphics g) {
        if (imageLoaded && soldierImage != null) {
            g.drawImage(soldierImage, x, y, width, height, null);
        } else {
            // Fallback drawing if image fails to load
            g.setColor(Color.GREEN);
            g.fillRect(x, y, width, height);
            g.setColor(Color.BLACK);
            g.drawRect(x, y, width, height);

            // Draw a simple soldier shape
            g.setColor(Color.WHITE);
            g.fillRect(x + 20, y, 10, 30); // Body
            g.fillRect(x + 15, y + 30, 20, 10); // Legs
            g.fillRect(x + 10, y + 10, 30, 15); // Head
        }
    }
}

class Zombie {
    int x, y, speed;
    int width = 55, height = 55;
    private Image zombieImage;
    private boolean imageLoaded = false;

    public Zombie(int x, int y, int speed) {
        this.x = x;
        this.y = y;
        this.speed = speed;
        loadImage();
    }

    private void loadImage() {
        // Try multiple possible image paths
        String[] imagePaths = {"zombie.png", "enemy.png", "images/zombie.png", "images/enemy.png"};
        for (String path : imagePaths) {
            try {
                zombieImage = new ImageIcon(path).getImage();
                imageLoaded = true;
                System.out.println("Zombie image loaded: " + path);
                return;
            } catch (Exception e) {
                // Try next path
            }
        }
        System.out.println("Zombie image not found, using default rectangle");
        imageLoaded = false;
    }

    public void draw(Graphics g) {
        if (imageLoaded && zombieImage != null) {
            g.drawImage(zombieImage, x, y, width, height, null);
        } else {
            // Fallback drawing if image fails to load
            g.setColor(new Color(100, 100, 100));
            g.fillRect(x, y, width, height);
            g.setColor(Color.RED);
            g.fillRect(x + 10, y + 10, 20, 15); // Head
            g.setColor(Color.WHITE);
            g.fillRect(x + 15, y + 15, 5, 5); // Eye
        }
    }

    public void move() {
        y += speed;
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
    int width = 40, height = 40;
    private Image bulletImage;
    private boolean imageLoaded = false;

    public Bullet(int x, int y) {
        this.x = x - width/2;
        this.y = y;
        loadImage();
    }

    private void loadImage() {
        // Try multiple possible image paths
        String[] imagePaths = {"bullet (2).png", "laser.png", "images/bullet.png", "images/laser.png"};
        for (String path : imagePaths) {
            try {
                bulletImage = new ImageIcon(path).getImage();
                imageLoaded = true;
                System.out.println("Bullet image loaded: " + path);
                return;
            } catch (Exception e) {
                // Try next path
            }
        }
        System.out.println("Bullet image not found, using default rectangle");
        imageLoaded = false;
    }

    public void draw(Graphics g) {
        if (imageLoaded && bulletImage != null) {
            g.drawImage(bulletImage, x, y, width, height, null);
        } else {
            // Fallback drawing if image fails to load
            g.setColor(Color.YELLOW);
            g.fillRect(x, y, width, height);
            g.setColor(Color.ORANGE);
            g.fillRect(x, y, width, 5); // Bullet tip
        }
    }

    public void move() {
        y -= 10;
    }

    public boolean collidesWith(Zombie zombie) {
        return x < zombie.x + zombie.width &&
                x + width > zombie.x &&
                y < zombie.y + zombie.height &&
                y + height > zombie.y;
    }
}