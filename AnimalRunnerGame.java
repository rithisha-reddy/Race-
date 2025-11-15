import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class AnimalRunnerGame extends JPanel implements ActionListener, KeyListener {
    // Game constants
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int PATH_WIDTH = 400;
    private static final int LANE_WIDTH = PATH_WIDTH / 3;
    private static final int ANIMAL_WIDTH = 60;
    private static final int ANIMAL_HEIGHT = 80;
    private static final int OBSTACLE_WIDTH = 50;
    private static final int OBSTACLE_HEIGHT = 50;
    private static final int PLAYER_SPEED = 10;
    private static final int INITIAL_OBSTACLE_SPEED = 5;

    // Game variables
    private Timer timer;
    private int playerX, playerY;
    private int score;
    private int highScore;
    private int obstacleSpeed;
    private boolean gameRunning;
    private boolean gameOver;

    // Path markings
    private ArrayList<Rectangle> pathMarkings;
    private int markingSpeed = 5;

    // Obstacles
    private ArrayList<Rectangle> obstacles;
    private ArrayList<String> obstacleTypes;
    private Random random;

    // Colors
    private Color pathColor = new Color(139, 69, 19); // Brown path
    private Color markingColor = Color.WHITE;
    private Color backgroundColor = new Color(34, 139, 34); // Forest green
    private Color[] obstacleColors = { Color.RED, Color.ORANGE, Color.MAGENTA };

    // Animal types
    private String[] animals = { "FOX", "RABBIT", "DEER" };
    private String currentAnimal = "FOX";
    private Color animalColor = Color.ORANGE;

    public AnimalRunnerGame() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(backgroundColor);
        setFocusable(true);
        addKeyListener(this);

        initGame();

        timer = new Timer(16, this); // ~60 FPS
        timer.start();
    }

    private void initGame() {
        playerX = WIDTH / 2 - ANIMAL_WIDTH / 2;
        playerY = HEIGHT - ANIMAL_HEIGHT - 20;
        score = 0;
        obstacleSpeed = INITIAL_OBSTACLE_SPEED;
        gameRunning = true;
        gameOver = false;

        random = new Random();
        obstacles = new ArrayList<>();
        obstacleTypes = new ArrayList<>();
        pathMarkings = new ArrayList<>();

        // Choose random animal
        currentAnimal = animals[random.nextInt(animals.length)];
        setAnimalColor();

        // Initialize path markings
        for (int i = 0; i < 10; i++) {
            pathMarkings.add(new Rectangle(
                    WIDTH / 2 - 5,
                    i * 100,
                    10,
                    40));
        }
    }

    private void setAnimalColor() {
        switch (currentAnimal) {
            case "FOX":
                animalColor = new Color(255, 140, 0); // Orange
                break;
            case "RABBIT":
                animalColor = Color.WHITE;
                break;
            case "DEER":
                animalColor = new Color(160, 120, 80); // Brown
                break;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Draw path
        int pathX = (WIDTH - PATH_WIDTH) / 2;
        g.setColor(pathColor);
        g.fillRect(pathX, 0, PATH_WIDTH, HEIGHT);

        // Draw path markings
        g.setColor(markingColor);
        for (Rectangle marking : pathMarkings) {
            g.fillRect(marking.x, marking.y, marking.width, marking.height);
        }

        // Draw lane dividers (forest edges)
        g.setColor(new Color(101, 67, 33)); // Dark brown
        g.drawLine(pathX + LANE_WIDTH, 0, pathX + LANE_WIDTH, HEIGHT);
        g.drawLine(pathX + 2 * LANE_WIDTH, 0, pathX + 2 * LANE_WIDTH, HEIGHT);

        // Draw player animal
        drawAnimal(g, playerX, playerY, animalColor, currentAnimal);

        // Draw obstacles
        for (int i = 0; i < obstacles.size(); i++) {
            Rectangle obstacle = obstacles.get(i);
            String type = obstacleTypes.get(i);
            drawObstacle(g, obstacle.x, obstacle.y, type);
        }

        // Draw score and info
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Score: " + score, 20, 30);
        g.drawString("High Score: " + highScore, 20, 60);
        g.drawString("Animal: " + currentAnimal, 20, 90);

        // Draw game over message
        if (gameOver) {
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 40));
            g.drawString("GAME OVER", WIDTH / 2 - 120, HEIGHT / 2 - 50);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("Press SPACE to restart", WIDTH / 2 - 120, HEIGHT / 2);
        }

        // Draw instructions
        g.setColor(Color.YELLOW);
        g.setFont(new Font("Arial", Font.PLAIN, 14));
        g.drawString("Use LEFT/RIGHT arrows to move", WIDTH - 250, 30);
        g.drawString("Avoid the obstacles!", WIDTH - 250, 50);
    }

    private void drawAnimal(Graphics g, int x, int y, Color color, String type) {
        g.setColor(color);

        // Animal body
        g.fillOval(x, y, ANIMAL_WIDTH, ANIMAL_HEIGHT - 20);

        // Head
        g.fillOval(x + ANIMAL_WIDTH / 4, y - 15, ANIMAL_WIDTH / 2, 30);

        // Eyes
        g.setColor(Color.WHITE);
        g.fillOval(x + ANIMAL_WIDTH / 3, y - 10, 8, 8);
        g.fillOval(x + 2 * ANIMAL_WIDTH / 3 - 8, y - 10, 8, 8);
        g.setColor(Color.BLACK);
        g.fillOval(x + ANIMAL_WIDTH / 3 + 2, y - 8, 4, 4);
        g.fillOval(x + 2 * ANIMAL_WIDTH / 3 - 6, y - 8, 4, 4);

        // Ears based on animal type
        g.setColor(color);
        if (type.equals("RABBIT")) {
            // Long rabbit ears
            g.fillOval(x + 10, y - 30, 15, 25);
            g.fillOval(x + ANIMAL_WIDTH - 25, y - 30, 15, 25);
        } else {
            // Regular ears for fox/deer
            g.fillOval(x + 15, y - 25, 10, 15);
            g.fillOval(x + ANIMAL_WIDTH - 25, y - 25, 10, 15);
        }

        // Legs
        g.fillRect(x + 5, y + ANIMAL_HEIGHT - 20, 10, 15);
        g.fillRect(x + ANIMAL_WIDTH - 15, y + ANIMAL_HEIGHT - 20, 10, 15);

        // Tail
        if (type.equals("FOX")) {
            g.setColor(new Color(200, 100, 0));
            g.fillOval(x + ANIMAL_WIDTH - 10, y + 20, 25, 15);
        }
    }

    private void drawObstacle(Graphics g, int x, int y, String type) {
        switch (type) {
            case "ROCK":
                g.setColor(Color.GRAY);
                g.fillOval(x, y, OBSTACLE_WIDTH, OBSTACLE_HEIGHT);
                g.setColor(Color.DARK_GRAY);
                g.drawOval(x, y, OBSTACLE_WIDTH, OBSTACLE_HEIGHT);
                break;

            case "BUSH":
                g.setColor(Color.GREEN);
                g.fillOval(x, y, OBSTACLE_WIDTH, OBSTACLE_HEIGHT);
                g.setColor(new Color(0, 100, 0));
                g.drawOval(x, y, OBSTACLE_WIDTH, OBSTACLE_HEIGHT);
                break;

            case "HOLE":
                g.setColor(Color.BLACK);
                g.fillOval(x, y, OBSTACLE_WIDTH, OBSTACLE_HEIGHT);
                g.setColor(Color.DARK_GRAY);
                g.drawOval(x + 5, y + 5, OBSTACLE_WIDTH - 10, OBSTACLE_HEIGHT - 10);
                break;
        }

        // Add some details
        g.setColor(Color.BLACK);
        g.drawRect(x, y, OBSTACLE_WIDTH, OBSTACLE_HEIGHT);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameRunning)
            return;

        // Move path markings
        for (int i = 0; i < pathMarkings.size(); i++) {
            Rectangle marking = pathMarkings.get(i);
            marking.y += markingSpeed;

            // Reset marking when it goes off screen
            if (marking.y > HEIGHT) {
                marking.y = -marking.height;
            }
        }

        // Move obstacles
        for (int i = 0; i < obstacles.size(); i++) {
            Rectangle obstacle = obstacles.get(i);
            obstacle.y += obstacleSpeed;

            // Remove obstacles that are off screen
            if (obstacle.y > HEIGHT) {
                obstacles.remove(i);
                obstacleTypes.remove(i);
                score++;
                i--;

                // Increase speed as score increases
                if (score % 5 == 0) {
                    obstacleSpeed++;
                }

                // Change animal every 10 points
                if (score % 10 == 0) {
                    currentAnimal = animals[random.nextInt(animals.length)];
                    setAnimalColor();
                }
            }
        }

        // Add new obstacles randomly
        if (random.nextInt(100) < 3) { // 3% chance each frame
            int lane = random.nextInt(3);
            int obstacleX = (WIDTH - PATH_WIDTH) / 2 + lane * LANE_WIDTH + (LANE_WIDTH - OBSTACLE_WIDTH) / 2;
            obstacles.add(new Rectangle(obstacleX, -OBSTACLE_HEIGHT, OBSTACLE_WIDTH, OBSTACLE_HEIGHT));

            // Random obstacle type
            String[] types = { "ROCK", "BUSH", "HOLE" };
            obstacleTypes.add(types[random.nextInt(types.length)]);
        }

        // Check for collisions
        Rectangle playerRect = new Rectangle(playerX, playerY, ANIMAL_WIDTH, ANIMAL_HEIGHT);
        for (Rectangle obstacle : obstacles) {
            if (playerRect.intersects(obstacle)) {
                gameOver = true;
                gameRunning = false;
                if (score > highScore) {
                    highScore = score;
                }
                break;
            }
        }

        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        int pathLeft = (WIDTH - PATH_WIDTH) / 2;
        int pathRight = pathLeft + PATH_WIDTH - ANIMAL_WIDTH;

        if (key == KeyEvent.VK_LEFT && playerX > pathLeft) {
            playerX -= PLAYER_SPEED;
        } else if (key == KeyEvent.VK_RIGHT && playerX < pathRight) {
            playerX += PLAYER_SPEED;
        } else if (key == KeyEvent.VK_SPACE) {
            if (gameOver) {
                initGame();
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("2D Animal Runner Game");
        AnimalRunnerGame game = new AnimalRunnerGame();

        frame.add(game);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setVisible(true);
    }
}