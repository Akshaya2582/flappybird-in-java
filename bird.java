package flappyBird;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class bird {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Flappy Bird - bird.java (package flappyBird)");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            GamePanel panel = new GamePanel();
            frame.add(panel);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    // Game panel as a static inner class
    static class GamePanel extends JPanel implements ActionListener, KeyListener, MouseListener {
        private final int WIDTH = 360;
        private final int HEIGHT = 640;

        // Bird
        private final int birdX = WIDTH / 8;
        private int birdY = HEIGHT / 2;
        private final int birdW = 34;
        private final int birdH = 24;
        private double velocity = 0;
        private final double gravity = 0.5;

        // Pipes
        private final int pipeW = 64;
        private final int pipeH = 512;
        private final int gap = 200;
        private final ArrayList<Pipe> pipes = new ArrayList<>();
        private final Random rand = new Random();

        // Game
        private final Timer timer;
        private boolean started = false;
        private boolean gameOver = false;
        private int score = 0;

        // Simple pipe descriptor
        private static class Pipe {
            int x, y;
            boolean passed = false;
            Pipe(int x, int y) { this.x = x; this.y = y; }
        }

        GamePanel() {
            setPreferredSize(new Dimension(WIDTH, HEIGHT));
            setBackground(new Color(135, 206, 235)); // sky color
            setFocusable(true);
            addKeyListener(this);
            addMouseListener(this);

            // Start timer (~60 FPS)
            timer = new Timer(17, this);
            timer.start();

            // initial pipes
            addPipe();
            addPipe();
        }

        private void addPipe() {
            // Create a pair by using a vertical offset for where the gap center is
            int offset = rand.nextInt(180) - 90; // -90..+89
            int centerY = (HEIGHT / 2) + offset;
            // Top pipe: y so that bottom of top pipe is centerY - gap/2
            pipes.add(new Pipe(WIDTH, centerY - gap/2 - pipeH)); // top
            // Bottom pipe: y = centerY + gap/2
            pipes.add(new Pipe(WIDTH, centerY + gap/2));         // bottom
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            // Bird
            g.setColor(Color.red);
            g.fillRect(birdX, birdY, birdW, birdH);

            // Pipes
            g.setColor(new Color(34, 139, 34)); // green
            for (Pipe p : pipes) {
                g.fillRect(p.x, p.y, pipeW, pipeH);
            }

            // Ground line
            g.setColor(new Color(210, 180, 140));
            g.fillRect(0, HEIGHT - 80, WIDTH, 80);

            // Score
            g.setColor(Color.black);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            g.drawString("Score: " + score, 10, 30);

            if (!started) {
                g.setFont(new Font("Arial", Font.BOLD, 20));
                g.drawString("Press SPACE or Click to Start", 30, HEIGHT / 2);
            }
            if (gameOver) {
                g.setFont(new Font("Arial", Font.BOLD, 28));
                g.drawString("GAME OVER", WIDTH/2 - 90, HEIGHT/2 - 10);
                g.setFont(new Font("Arial", Font.BOLD, 16));
                g.drawString("Press SPACE to Restart", WIDTH/2 - 95, HEIGHT/2 + 20);
            }
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (!started || gameOver) {
                repaint();
                return;
            }

            // Physics
            velocity += gravity;
            birdY += (int)velocity;

            // Move pipes
            for (Pipe p : pipes) {
                p.x -= 3;
                // Count score when a pipe pair passes the bird: mark 'passed' on the top pipe
                if (!p.passed && p.x + pipeW < birdX && p.y < 0) {
                    // only increment when it's the top pipe of a pair (y < 0 we used to place top pipe)
                    score++;
                    p.passed = true;
                }
            }

            // Remove off-screen pipes (we add pairs, so remove two at a time)
            if (!pipes.isEmpty() && pipes.get(0).x + pipeW < 0) {
                // remove first two entries (top + bottom)
                if (pipes.size() >= 2) {
                    pipes.remove(0);
                    pipes.remove(0);
                }
                addPipe();
            }

            // Collision detection with pipes
            Rectangle birdRect = new Rectangle(birdX, birdY, birdW, birdH);
            for (Pipe p : pipes) {
                Rectangle pipeRect = new Rectangle(p.x, p.y, pipeW, pipeH);
                if (birdRect.intersects(pipeRect)) {
                    gameOver = true;
                }
            }

            // Collision with floor/ceiling
            if (birdY < 0 || birdY + birdH > HEIGHT - 80) {
                gameOver = true;
            }

            repaint();
        }

        // Flap (jump) action
        private void flap() {
            if (gameOver) {
                // restart
                birdY = HEIGHT / 2;
                velocity = 0;
                pipes.clear();
                addPipe();
                addPipe();
                score = 0;
                gameOver = false;
                started = false; // require a start input again (optional)
                return;
            }

            if (!started) started = true;
            velocity = -8;
        }

        // KeyListener
        @Override
        public void keyPressed(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_SPACE) flap();
        }
        @Override public void keyReleased(KeyEvent e) {}
        @Override public void keyTyped(KeyEvent e) {}

        // MouseListener
        @Override public void mouseClicked(MouseEvent e) { flap(); }
        @Override public void mousePressed(MouseEvent e) {}
        @Override public void mouseReleased(MouseEvent e) {}
        @Override public void mouseEntered(MouseEvent e) {}
        @Override public void mouseExited(MouseEvent e) {}
    }
}