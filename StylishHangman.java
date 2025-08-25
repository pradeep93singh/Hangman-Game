import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.*;
import java.util.List;

/**
 * StylishHangman.java
 * Single-file stylish Hangman in Swing.
 *
 * Compile:
 *   javac StylishHangman.java
 * Run:
 *   java StylishHangman
 *
 * Notes:
 * - Simple word list included; you can replace or load from file.
 * - Uses custom painting for gradient background and hangman drawing.
 */
public class StylishHangman extends JFrame {
    private static final int MAX_WRONG = 6;
    private final List<String> words = Arrays.asList(
            "PROGRAMMING", "COMPUTER", "HANGMAN", "JAVA", "SWING",
            "INTERFACE", "KEYBOARD", "DEVELOPER", "GRADIENT", "ALGORITHM"
    );

    private String secret;
    private char[] revealed;
    private Set<Character> wrongGuesses = new HashSet<>();
    private Set<Character> correctGuesses = new HashSet<>();
    private int wrongCount = 0;

    private JLabel wordLabel;
    private JLabel statusLabel;
    private JPanel lettersPanel;
    private HangmanCanvas canvas;
    private JButton newGameBtn;

    public StylishHangman() {
        setTitle("Stylish Hangman 🎨");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        initUI();
        newGame();
    }

    private void initUI() {
        // Root layout
        setLayout(new BorderLayout());

        // Top bar (title + status)
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(12, 18, 12, 18));

        JLabel title = new JLabel("✦ Stylish Hangman ✦");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        topBar.add(title, BorderLayout.WEST);

        statusLabel = new JLabel("Guess the word!");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        statusLabel.setForeground(new Color(255, 245, 230));
        topBar.add(statusLabel, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // Center split: left canvas, right game info
        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);

        canvas = new HangmanCanvas();
        canvas.setPreferredSize(new Dimension(520, 420));
        center.add(canvas, BorderLayout.CENTER);

        // Right panel with word display, letters, and new game
        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BorderLayout());
        right.setBorder(new EmptyBorder(20, 20, 20, 20));
        right.setPreferredSize(new Dimension(340, 420));

        // Word display card
        JPanel wordCard = cardPanel();
        wordCard.setLayout(new BoxLayout(wordCard, BoxLayout.Y_AXIS));
        JLabel hint = new JLabel("Word:");
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        wordCard.add(hint);

        wordLabel = new JLabel();
        wordLabel.setFont(new Font("Consolas", Font.BOLD, 36));
        wordLabel.setBorder(new EmptyBorder(10, 0, 14, 0));
        wordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        wordCard.add(wordLabel);

        right.add(wordCard, BorderLayout.NORTH);

        // Letters grid card
        JPanel lettersCard = cardPanel();
        lettersCard.setLayout(new BorderLayout());
        lettersCard.setBorder(new EmptyBorder(12,12,12,12));
        JLabel choose = new JLabel("Tap letters:");
        choose.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lettersCard.add(choose, BorderLayout.NORTH);

        lettersPanel = new JPanel(new GridLayout(3, 9, 6, 6));
        lettersPanel.setOpaque(false);
        lettersPanel.setBorder(new EmptyBorder(10, 6, 10, 6));
        lettersCard.add(lettersPanel, BorderLayout.CENTER);
        right.add(lettersCard, BorderLayout.CENTER);

        // Bottom control: New Game + wrong guesses
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(12, 0, 0, 0));

        newGameBtn = new JButton("New Game");
        newGameBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        newGameBtn.addActionListener(e -> newGame());
        bottom.add(newGameBtn, BorderLayout.WEST);

        JLabel wrongLabel = new JLabel("Wrong: ");
        wrongLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        wrongLabel.setForeground(new Color(255, 220, 220));
        bottom.add(wrongLabel, BorderLayout.EAST);

        right.add(bottom, BorderLayout.SOUTH);

        center.add(right, BorderLayout.EAST);

        // Put center onto a layered glass-panel to draw beautiful gradient
        add(new GradientPanel(center), BorderLayout.CENTER);

        // populate letters
        populateLetters();
    }

    private JPanel cardPanel() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255,255,255,60), 1, true),
                new EmptyBorder(12,12,12,12)
        ));
        return p;
    }

    private void populateLetters() {
        lettersPanel.removeAll();
        for (char c = 'A'; c <= 'Z'; c++) {
            JButton b = new JButton(String.valueOf(c));
            b.setFont(new Font("Segoe UI", Font.BOLD, 16));
            b.setFocusPainted(false);
            b.setBackground(new Color(255,255,255,200));
            b.setBorder(BorderFactory.createEmptyBorder(6,6,6,6));
            char finalC = c;
            b.addActionListener(e -> {
                b.setEnabled(false);
                guessLetter(finalC);
            });
            lettersPanel.add(b);
        }
    }

    private void newGame() {
        secret = words.get(new Random().nextInt(words.size()));
        revealed = new char[secret.length()];
        Arrays.fill(revealed, '_');
        wrongGuesses.clear();
        correctGuesses.clear();
        wrongCount = 0;
        updateWordLabel();
        enableAllLetterButtons(true);
        statusLabel.setText("Good luck! 🎯");
        canvas.repaint();
    }

    private void enableAllLetterButtons(boolean enabled) {
        for (Component comp : lettersPanel.getComponents()) {
            if (comp instanceof JButton) ((JButton)comp).setEnabled(enabled);
        }
    }

    private void guessLetter(char ch) {
        boolean found = false;
        for (int i = 0; i < secret.length(); i++) {
            if (secret.charAt(i) == ch) {
                revealed[i] = ch;
                found = true;
                correctGuesses.add(ch);
            }
        }
        if (!found) {
            wrongGuesses.add(ch);
            wrongCount++;
            statusLabel.setText("Wrong guesses: " + wrongCount + " / " + MAX_WRONG);
        } else {
            statusLabel.setText("Nice! keep going ✨");
        }
        updateWordLabel();
        canvas.repaint();
        checkGameEnd();
    }

    private void updateWordLabel() {
        StringBuilder sb = new StringBuilder();
        for (char c : revealed) sb.append(c).append(' ');
        wordLabel.setText(sb.toString().trim());
    }

    private void checkGameEnd() {
        if (String.valueOf(revealed).equals(secret)) {
            endGame(true);
        } else if (wrongCount >= MAX_WRONG) {
            endGame(false);
        }
    }

    private void endGame(boolean win) {
        enableAllLetterButtons(false);
        String message;
        if (win) {
            message = "<html><center>You won! 🎉<br>Word: <b>" + secret + "</b></center></html>";
            statusLabel.setText("You won! Press New Game to play again.");
        } else {
            message = "<html><center>You lost 😢<br>Word was: <b>" + secret + "</b></center></html>";
            statusLabel.setText("You lost. Press New Game to try again.");
            // reveal the word
            for (int i = 0; i < secret.length(); i++) revealed[i] = secret.charAt(i);
            updateWordLabel();
        }

        // colorful dialog
        JOptionPane.showMessageDialog(this, message, win ? "Victory" : "Defeat",
                JOptionPane.PLAIN_MESSAGE, null);
    }

    // Custom panel that draws gradient and the center content on top
    private static class GradientPanel extends JPanel {
        private final JComponent content;
        GradientPanel(JComponent content) {
            this.content = content;
            setLayout(new GridBagLayout());
            setOpaque(true);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0; gbc.gridy = 0;
            gbc.fill = GridBagConstraints.BOTH;
            gbc.weightx = 1.0; gbc.weighty = 1.0;
            add(content, gbc);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D)g.create();
            int w = getWidth(), h = getHeight();
            Color c1 = new Color(20, 30, 48);   // deep navy
            Color c2 = new Color(80, 43, 99);   // purple-ish
            GradientPaint gp = new GradientPaint(0, 0, c1, w, h, c2);
            g2.setPaint(gp);
            g2.fillRect(0,0,w,h);

            // subtle vignette
            RadialGradientPaint rg = new RadialGradientPaint(
                    new Point(w/2, h/3), Math.max(w,h)*0.9f,
                    new float[]{0f, 0.8f, 1f},
                    new Color[]{new Color(255,255,255,12), new Color(0,0,0,60), new Color(0,0,0,140)}
            );
            g2.setPaint(rg);
            g2.fillRect(0,0,w,h);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Canvas that draws hangman based on wrongCount
    private class HangmanCanvas extends JPanel {
        HangmanCanvas() {
            setOpaque(false);
            setBorder(new EmptyBorder(18,18,18,18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int W = getWidth(), H = getHeight();
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Draw stylized card
            int cardW = Math.min(W - 40, 480);
            int cardH = Math.min(H - 40, 420);
            int x = (W - cardW) / 2;
            int y = (H - cardH) / 2;
            RoundRectangle2D.Float rr = new RoundRectangle2D.Float(x, y, cardW, cardH, 20, 20);
            g2.setColor(new Color(255,255,255,18));
            g2.fill(rr);
            g2.setColor(new Color(255,255,255,80));
            g2.setStroke(new BasicStroke(2f));
            g2.draw(rr);

            // Draw title inside card
            g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
            g2.setColor(new Color(255,235,200));
            g2.drawString("The Gallows", x + 18, y + 36);

            // Hangman base coordinates relative
            int baseX = x + 60;
            int baseY = y + cardH - 60;
            int poleHeight = 220;
            int beamLen = 120;

            // draw ground / base
            g2.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(50, 80, 90, 200));
            g2.drawLine(baseX - 60, baseY + 10, baseX + 120, baseY + 10);

            // draw pole and beam
            g2.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(200, 200, 200, 200));
            g2.drawLine(baseX, baseY, baseX, baseY - poleHeight);
            g2.drawLine(baseX, baseY - poleHeight, baseX + beamLen, baseY - poleHeight);
            g2.drawLine(baseX + beamLen, baseY - poleHeight, baseX + beamLen, baseY - poleHeight + 30); // short rope

            // Draw rope
            g2.setStroke(new BasicStroke(3f));
            g2.setColor(new Color(230, 210, 150));
            g2.drawLine(baseX + beamLen, baseY - poleHeight + 30, baseX + beamLen, baseY - poleHeight + 60);

            // Hangman parts: 1 head, 2 body, 2 arms, 2 legs (total up to MAX_WRONG)
            int hx = baseX + beamLen;
            int hy = baseY - poleHeight + 90;

            // For animation-like feel, draw each part only if wrongCount >= needed
            if (wrongCount >= 1) {
                // head
                g2.setColor(new Color(247, 200, 96));
                g2.fillOval(hx - 20, hy - 20, 40, 40);
                g2.setColor(Color.DARK_GRAY);
                g2.drawOval(hx - 20, hy - 20, 40, 40);
            }
            if (wrongCount >= 2) {
                // torso
                g2.setStroke(new BasicStroke(4f));
                g2.drawLine(hx, hy + 20, hx, hy + 85);
            }
            if (wrongCount >= 3) {
                // left arm
                g2.drawLine(hx, hy + 40, hx - 40, hy + 65);
            }
            if (wrongCount >= 4) {
                // right arm
                g2.drawLine(hx, hy + 40, hx + 40, hy + 65);
            }
            if (wrongCount >= 5) {
                // left leg
                g2.drawLine(hx, hy + 85, hx - 30, hy + 130);
            }
            if (wrongCount >= 6) {
                // right leg
                g2.drawLine(hx, hy + 85, hx + 30, hy + 130);
            }

            // display wrong letters on the bottom-right of the card
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            g2.setColor(new Color(255,200,200));
            StringBuilder wg = new StringBuilder();
            for (char c : wrongGuesses) wg.append(c).append(' ');
            g2.drawString("Wrong Letters: " + wg.toString(), x + 18, baseY - 10);

            g2.dispose();
        }
    }

    public static void main(String[] args) {
        // nice look & feel if available
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            StylishHangman sh = new StylishHangman();
            sh.setVisible(true);
        });
    }
}
