import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import javax.sound.sampled.*;
import java.io.*;
import javax.imageio.ImageIO;

public class StarBlazersGame extends JFrame implements ActionListener, KeyListener {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int SPACESHIP_WIDTH = 60;
    private static final int SPACESHIP_HEIGHT = 40;
    private static final int ENEMY_WIDTH = 30;
    private static final int ENEMY_HEIGHT = 30;
    private static final int BULLET_WIDTH = 5;
    private static final int BULLET_HEIGHT = 10;
    private static final int ENEMY_BULLET_WIDTH = 3;
    private static final int ENEMY_BULLET_HEIGHT = 8;

    private int spaceshipX = WIDTH / 2 - SPACESHIP_WIDTH / 2;
    private final int spaceshipY = HEIGHT - 50;
    private final int spaceshipSpeed;

    {
        spaceshipSpeed = 20;
    }

    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Bullet> bullets = new ArrayList<>();
    private final List<EnemyBullet> enemyBullets = new ArrayList<>();

    private int score = 0;
    private int level = 1;
    private int enemiesToDestroy = 5;
    private int lives = 3;

    private Image backgroundImage;
    private Image enemyImage;
    private Image spaceshipImage;

    private boolean inGame = false;
    private boolean isPaused = false;

    private final StartMenu startMenu;
    private final PauseMenu pauseMenu;
    private GamePanel gamePanel;

    private Clip backgroundMusic;

    private void playBackgroundMusic(String filePath) {
        try {
            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(new File(filePath).getAbsoluteFile());
            backgroundMusic = AudioSystem.getClip();
            backgroundMusic.open(audioInputStream);
            backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY); // Loop the music
        } catch (LineUnavailableException | UnsupportedAudioFileException | IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        // Implementation can be empty if you don't need to handle key released events
    }

    private void playSound(String filePath, boolean loop) {
        try {
            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(new File(filePath).getAbsoluteFile());
            Clip clip = AudioSystem.getClip();
            clip.open(audioInputStream);
            if (loop) {
                clip.loop(Clip.LOOP_CONTINUOUSLY);
            } else {
                clip.start();
            }
        } catch (LineUnavailableException | UnsupportedAudioFileException | IOException e) {
            e.printStackTrace();
        }
    }

    public StarBlazersGame() {
        // Load images first
        try {
            backgroundImage = ImageIO.read(new File("background_image.png"));
            if (backgroundImage != null) {
                System.out.println(
                        "Background loaded: " + backgroundImage.getWidth(null) + "x" + backgroundImage.getHeight(null));
            } else {
                System.err.println("Background image is null after read!");
            }
            enemyImage = ImageIO.read(new File("enemy_image.jpg"));
            spaceshipImage = ImageIO.read(new File("spaceship_image.jpg"));
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Failed to load images!");
        }

        // setSize(WIDTH, HEIGHT); // Removed in favor of pack()
        setResizable(false);
        setTitle("StarBlazers Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBackground(Color.black);

        Timer timer = new Timer(20, this);
        timer.start();

        gamePanel = new GamePanel();
        gamePanel.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        gamePanel.setBackground(Color.BLACK);
        gamePanel.setLayout(new GridBagLayout()); // Center the menus
        add(gamePanel);

        pack(); // Pack the frame to respect GamePanel's preferred size

        // Move KeyListener to GamePanel
        gamePanel.addKeyListener(this);
        gamePanel.setFocusable(true);
        gamePanel.requestFocusInWindow();
        gamePanel.setFocusTraversalKeysEnabled(false);

        startMenu = new StartMenu();
        startMenu.setVisible(true);
        startMenu.setOpaque(false); // Make transparent
        // gamePanel.add(startMenu); // No components in StartMenu, so maybe don't add,
        // or add for future

        pauseMenu = new PauseMenu();
        pauseMenu.setVisible(false);
        pauseMenu.setOpaque(false); // Make transparent
        gamePanel.add(pauseMenu); // Add to GamePanel so it draws on top

        initializeEnemies();
        playBackgroundMusic("1.wav"); // Replace with your audio file path

    }

    // Inner class for GamePanel
    private class GamePanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);

            if (startMenu.isVisible()) {
                drawStartMenu(g);
            } else if (isPaused) {
                drawPauseMenu(g);
            } else if (inGame) {
                // g.setColor(Color.white);
                // g.fillRect(spaceshipX, spaceshipY, SPACESHIP_WIDTH, SPACESHIP_HEIGHT);
                g.drawImage(spaceshipImage, spaceshipX, spaceshipY, SPACESHIP_WIDTH, SPACESHIP_HEIGHT, this);

                for (Enemy enemy : enemies) {
                    // g.setColor(Color.green);
                    // g.fillRect(enemy.getX(), enemy.getY(), ENEMY_WIDTH, ENEMY_HEIGHT);
                    g.drawImage(enemyImage, enemy.getX(), enemy.getY(), ENEMY_WIDTH, ENEMY_HEIGHT, this);

                }

                for (Bullet bullet : bullets) {
                    g.setColor(Color.blue);
                    g.fillRect(bullet.getX(), bullet.getY(), BULLET_WIDTH, BULLET_HEIGHT);
                }

                for (EnemyBullet enemyBullet : enemyBullets) {
                    g.setColor(Color.red);
                    g.fillRect(enemyBullet.getX(), enemyBullet.getY(), ENEMY_BULLET_WIDTH, ENEMY_BULLET_HEIGHT);
                }

                if (startMenu.isVisible()) {
                    drawStartMenu(g);
                }

                g.setColor(Color.white);
                g.drawString("Score: " + score, 10, 20);
                g.drawString("Level: " + level, 10, 40);
                g.drawString("Lives: " + lives, 10, 60);
                g.drawString("Enemies Left: " + enemies.size(), 10, 80);
                int heartSize = 20; // Size of heart symbol
                int padding = 5; // Padding between hearts and screen edges
                int heartsX = getWidth() - (padding + heartSize) * lives; // Adjust position based on number of lives
                int heartsY = padding + heartSize;
                for (int i = 0; i < lives; i++) {
                    g.setColor(Color.red); // Change color if needed
                    g.fillOval(heartsX, heartsY, heartSize, heartSize); // Use oval to create heart shape
                    heartsX += heartSize + padding; // Update X position for the next heart
                }
            } else {
                g.setColor(Color.white);
                g.setFont(new Font("Arial", Font.BOLD, 40));
                drawCenteredString(g, "Game Over", getWidth(), getHeight() / 2 - 50);

                g.setFont(new Font("Arial", Font.PLAIN, 20));
                drawCenteredString(g, "Final Score: " + score, getWidth(), getHeight() / 2 + 10);
                drawCenteredString(g, "Press R to Restart", getWidth(), getHeight() / 2 + 40);
                drawCenteredString(g, "Press Q to Quit", getWidth(), getHeight() / 2 + 70);
            }
        }

        private void drawCenteredString(Graphics g, String text, int width, int y) {
            FontMetrics metrics = g.getFontMetrics(g.getFont());
            int x = (width - metrics.stringWidth(text)) / 2;
            g.drawString(text, x, y);
        }
    }

    private void initializeEnemies() {
        Random random = new Random();
        for (int i = 0; i < enemiesToDestroy; i++) {
            int x = random.nextInt(WIDTH - ENEMY_WIDTH);
            int y = random.nextInt(200);
            enemies.add(new Enemy(x, y));
        }
    }

    private void toggleStartMenu() {
        startMenu.setVisible(!startMenu.isVisible());
        inGame = true;
    }

    private void drawStartMenu(Graphics g) {
        g.setColor(Color.white);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        g.drawString("StarBlazers Game", WIDTH / 2 - 200, HEIGHT / 2 - 60);
        g.setFont(new Font("Arial", Font.PLAIN, 20));
        g.drawString("Press S to start", WIDTH / 2 - 100, HEIGHT / 2);
        g.drawString("Press Q to quit", WIDTH / 2 - 100, HEIGHT / 2 + 30);
    }

    private void togglePause() {
        isPaused = !isPaused;
        pauseMenu.setVisible(isPaused);

        repaint();
    }

    private void drawPauseMenu(Graphics g) {
        g.setColor(Color.white);
        g.setFont(new Font("Arial", Font.BOLD, 30));
        g.drawString("Game Paused", WIDTH / 2 - 120, HEIGHT / 2 - 30);
        g.setFont(new Font("Arial", Font.PLAIN, 20));
        g.drawString("Score: " + score, WIDTH / 2 - 100, HEIGHT / 2 + 20);
        g.drawString("Press R to restart", WIDTH / 2 - 100, HEIGHT / 2 + 50);
        g.drawString("Press Q to quit", WIDTH / 2 - 100, HEIGHT / 2 + 80);
        g.drawString("Press E to resume", WIDTH / 2 - 120, HEIGHT / 2 + 110);
    }

    public void actionPerformed(ActionEvent e) {
        if (inGame && !isPaused) {
            moveSpaceship();
            moveEnemies();
            moveBullets();
            moveEnemyBullets(); // Added method to move enemy bullets
            checkCollisions();
            checkLevelCompletion();
        }

        gamePanel.repaint();
    }

    private void playPlayerBulletSound() {
        playSound("player_bullet_sound.wav", false); // Replace with your player bullet sound file path
    }

    private void playEnemyBulletSound() {
        playSound("enemy_bullet_sound.wav", false); // Replace with your enemy bullet sound file path
    }

    private void playEnemyDeathSound() {
        playSound("enemy_life_lost.wav", false);
    }

    private void playLifeLostSound() {
        playSound("life_lost_sound.wav", false); // Replace with your life lost sound file path
    }

    private void moveSpaceship() {
        if (spaceshipX < 0) {
            spaceshipX = 0;
        } else if (spaceshipX > WIDTH - SPACESHIP_WIDTH) {
            spaceshipX = WIDTH - SPACESHIP_WIDTH;
        }
    }

    private void moveEnemies() {
        for (Enemy enemy : enemies) {
            enemy.move();
        }
    }

    private void moveBullets() {
        Iterator<Bullet> iterator = bullets.iterator();
        while (iterator.hasNext()) {
            Bullet bullet = iterator.next();
            bullet.move();
            if (bullet.getY() < 0) {
                iterator.remove();
            }
        }
    }

    private void moveEnemyBullets() {
        Iterator<EnemyBullet> iterator = enemyBullets.iterator();
        while (iterator.hasNext()) {
            EnemyBullet bullet = iterator.next();
            bullet.move();
            if (bullet.getY() > HEIGHT) {
                iterator.remove();
            }
        }
    }

    private void checkCollisions() {
        // Collision check between player's bullets and enemies
        for (Bullet bullet : new ArrayList<>(bullets)) {
            for (Enemy enemy : new ArrayList<>(enemies)) {
                if (bullet.intersects(enemy)) {
                    bullets.remove(bullet);
                    enemies.remove(enemy);
                    score += 10;
                    playEnemyDeathSound(); // Play sound when enemy dies
                }
            }
        }

        // Collision check between enemy bullets and the player
        for (EnemyBullet enemyBullet : new ArrayList<>(enemyBullets)) {
            if (enemyBullet.intersects(spaceshipX, spaceshipY, SPACESHIP_WIDTH, SPACESHIP_HEIGHT)) {
                enemyBullets.remove(enemyBullet);
                lives--; // Reduce lives by 1 when hit
                playLifeLostSound(); // Always play life lost sound when hit

                if (lives <= 0) {
                    inGame = false;
                } else {
                    resetGame(); // Reset the game when a life is lost
                }
            }
        }

        // Collision check between enemies and the player
        for (Enemy enemy : new ArrayList<>(enemies)) {
            if (spaceshipIntersects(enemy)) {
                enemies.remove(enemy);
                lives--; // Reduce lives by 1 when hit by an enemy
                playLifeLostSound(); // Always play life lost sound when hit

                if (lives <= 0) {
                    inGame = false;
                } else {
                    resetGame(); // Reset the game when a life is lost
                }
            }
        }
    }

    private boolean spaceshipIntersects(Enemy enemy) {
        Rectangle spaceshipRect = new Rectangle(spaceshipX, spaceshipY, SPACESHIP_WIDTH, SPACESHIP_HEIGHT);
        Rectangle enemyRect = new Rectangle(enemy.getX(), enemy.getY(), ENEMY_WIDTH, ENEMY_HEIGHT);
        return spaceshipRect.intersects(enemyRect);
    }

    private void checkLevelCompletion() {
        if (enemies.isEmpty()) {
            level++;
            enemiesToDestroy += 2;
            initializeEnemies();
            bullets.clear();
            enemyBullets.clear();
        }
    }

    private void resetGame() {
        // Reset player or game state minorly
        bullets.clear();
        enemyBullets.clear();
        enemies.clear();
        initializeEnemies();
    }

    private void restartGame() {
        score = 0;
        level = 1;
        lives = 3;
        enemiesToDestroy = 5;
        bullets.clear();
        enemies.clear();
        enemyBullets.clear();
        initializeEnemies();
        inGame = true;
        isPaused = false;
        pauseMenu.setVisible(false);
        startMenu.setVisible(false);
        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        if (startMenu.isVisible()) {
            if (key == KeyEvent.VK_S) {
                toggleStartMenu();
            } else if (key == KeyEvent.VK_Q) {
                System.exit(0);
            }
        } else if (isPaused) {
            if (key == KeyEvent.VK_R) { // Restart with R key
                restartGame();
            } else if (key == KeyEvent.VK_Q) { // Quit with Q key
                System.exit(0);
            } else if (key == KeyEvent.VK_E || key == KeyEvent.VK_P) { // Resume with E or P key
                togglePause();
            }
        } else if (inGame) {
            if (key == KeyEvent.VK_LEFT) {
                spaceshipX -= spaceshipSpeed;
            } else if (key == KeyEvent.VK_RIGHT) {
                spaceshipX += spaceshipSpeed;
            } else if (key == KeyEvent.VK_SPACE) {
                bullets.add(new Bullet(spaceshipX + SPACESHIP_WIDTH / 2 - BULLET_WIDTH / 2, spaceshipY));
                playPlayerBulletSound();
            } else if (key == KeyEvent.VK_P) { // Toggle pause with P key
                togglePause();
            }
        } else {
            if (key == KeyEvent.VK_R) { // Restart with R key
                restartGame();
            } else if (key == KeyEvent.VK_Q) { // Quit with Q key
                System.exit(0);
            }
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    private class Bullet {
        private int x;
        private int y;

        public Bullet(int x, int y) {
            this.x = x;
            this.y = y;
        }

        public int getX() {
            return x;
        }

        public int getY() {
            return y;
        }

        public void move() {
            y -= 10;
        }

        public boolean intersects(Enemy enemy) {
            Rectangle bulletRect = new Rectangle(x, y, BULLET_WIDTH, BULLET_HEIGHT);
            Rectangle enemyRect = new Rectangle(enemy.getX(), enemy.getY(), ENEMY_WIDTH, ENEMY_HEIGHT);
            return bulletRect.intersects(enemyRect);
        }
    }

    private class Enemy {
        private int x;
        private int y;
        private int speed = 2;

        public Enemy(int x, int y) {
            this.x = x;
            this.y = y;
        }

        public int getX() {
            return x;
        }

        public int getY() {
            return y;
        }

        public void move() {
            y += speed;
            if (y > HEIGHT) {
                y = 0;
                x = new Random().nextInt(WIDTH - ENEMY_WIDTH);
            }
            // Shoot randomly
            if (new Random().nextInt(100) < 2) { // 2% chance to shoot
                enemyBullets.add(new EnemyBullet(x + ENEMY_WIDTH / 2 - ENEMY_BULLET_WIDTH / 2, y + ENEMY_HEIGHT));
                playEnemyBulletSound();
            }
        }
    }

    private class EnemyBullet {
        private int x;
        private int y;

        public EnemyBullet(int x, int y) {
            this.x = x;
            this.y = y;
        }

        public int getX() {
            return x;
        }

        public int getY() {
            return y;
        }

        public void move() {
            y += 5;
        }

        public boolean intersects(int x, int y, int width, int height) {
            Rectangle bulletRect = new Rectangle(this.x, this.y, ENEMY_BULLET_WIDTH, ENEMY_BULLET_HEIGHT);
            Rectangle targetRect = new Rectangle(x, y, width, height);
            return bulletRect.intersects(targetRect);
        }
    }

    private class StartMenu extends JPanel {
        public StartMenu() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        }
    }

    private class PauseMenu extends JPanel {
        public PauseMenu() {
            // Buttons removed as per request.
            // Navigation is handled via keyboard shortcuts (R, Q, E).
            setOpaque(false);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            StarBlazersGame game = new StarBlazersGame();
            game.setVisible(true);
        });
    }
}
