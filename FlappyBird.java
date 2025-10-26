import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class FlappyBird extends JPanel implements ActionListener, KeyListener {
    private Timer timer;
    private int score = 0;
    private Bird bird;
    private ArrayList<Pipe> pipes;
    private boolean gameOver = false;
    private int pipeSpacing = 200;
    private int pipeWidth = 60;
    private int gravity = 2;
    private int jumpHeight = 40;

    public FlappyBird() {
        bird = new Bird(100, 300, 20, 20);
        pipes = new ArrayList<>();
        setPreferredSize(new Dimension(400, 600));
        setBackground(new Color(135, 206, 235)); // Sky blue
        setFocusable(true);
        addKeyListener(this);

        timer = new Timer(20, this);
        timer.start();

        // Initial pipes
        for (int i = 0; i < 3; i++) {
            addPipe(400 + i * pipeSpacing);
        }
    }

    private void addPipe(int x) {
        Random rand = new Random();
        int height = rand.nextInt(250) + 50;
        pipes.add(new Pipe(x, 0, pipeWidth, height));
        pipes.add(new Pipe(x, height + 150, pipeWidth, 600 - height - 150));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Draw bird
        g.setColor(Color.YELLOW);
        g.fillOval(bird.x, bird.y, bird.width, bird.height);

        // Draw pipes
        g.setColor(Color.GREEN);
        for (Pipe pipe : pipes) {
            g.fillRect(pipe.x, pipe.y, pipe.width, pipe.height);
        }

        // Draw score
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 24));
        g.drawString("Score: " + score, 10, 30);

        if (gameOver) {
            g.setFont(new Font("Arial", Font.BOLD, 48));
            g.setColor(Color.RED);
            g.drawString("GAME OVER", 50, 300);
            timer.stop();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameOver) {
            bird.y += gravity;

            for (Pipe pipe : pipes) {
                pipe.x -= 4;
            }

            // Check collisions and scoring
            ArrayList<Pipe> newPipes = new ArrayList<>();
            for (int i = 0; i < pipes.size(); i += 2) { // each pipe pair
                Pipe topPipe = pipes.get(i);
                Pipe bottomPipe = pipes.get(i + 1);

                if (topPipe.x + pipeWidth < 0) {
                    score++;
                    addPipe(400);
                    continue; // remove old pipes
                } else {
                    newPipes.add(topPipe);
                    newPipes.add(bottomPipe);
                }

                if (bird.getBounds().intersects(topPipe.getBounds()) || bird.getBounds().intersects(bottomPipe.getBounds())) {
                    gameOver = true;
                }
            }
            pipes = newPipes;

            if (bird.y > getHeight() - bird.height || bird.y < 0) {
                gameOver = true;
            }

            repaint();
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (!gameOver && e.getKeyCode() == KeyEvent.VK_SPACE) {
            bird.y -= jumpHeight;
            if (bird.y < 0) bird.y = 0;
        } else if (gameOver && e.getKeyCode() == KeyEvent.VK_R) {
            // Restart game
            bird.y = 300;
            score = 0;
            pipes.clear();
            for (int i = 0; i < 3; i++) addPipe(400 + i * pipeSpacing);
            gameOver = false;
            timer.start();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}
    @Override
    public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        JFrame frame = new JFrame("Flappy Bird Java");
        FlappyBird game = new FlappyBird();
        frame.add(game);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.setVisible(true);
    }
}
