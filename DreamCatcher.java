import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class DreamCatcher extends JPanel implements KeyListener, ActionListener {
    //--- IMAGES ---
    private Image starIMG = new ImageIcon("images/Gold Star.png").getImage();

    //--- BASKET ---
    private int basketX = 300;
    private int basketY = 500; 
    private int basketW = 80;
    private int basketH = 20; 

    //--- STAR ---
    private int starX = 300;
    private int starY = 50;
    private int starWH = 50;
    private int starS = 5; 
    private int superstarS = 20;
    private double angle = 0;

    //--- GAME STATE ---
    private int score = 0; 
    private enum gameState {TITLE_SCREEN, GAME_SCREEN, END_SCREEN};
    gameState currGameState = gameState.TITLE_SCREEN;
    private final Random random = new Random();
    private final Timer timer;

    //--- SETUP ---
    public DreamCatcher() {
        timer = new Timer(25, this);
        timer.start();
        
        setFocusable(true);
        addKeyListener(this);
    }

    //--- DRAWINGS ---
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Font font = new Font("Arial", Font.BOLD, 30);
        FontMetrics metrics = g.getFontMetrics(font);
        
        //--- TITLE SCREEN ---
        if(currGameState == gameState.TITLE_SCREEN) {
            g.setColor(new Color(0x7d80e3));
            g.fillRect(0, 0, getWidth(), getHeight());

            g.setColor(Color.WHITE);
            g.setFont(font);
            String goText = "Start game by pressing the Space Bar";
            g.drawString(goText , getWidth()/2 - metrics.stringWidth(goText)/2, getHeight()/2);
        
        //--- GAME SCREEN ---
        }else if(currGameState == gameState.GAME_SCREEN) {
            //Background
            g.setColor(new Color(0x82befd));
            g.fillRect(0, 0, getWidth(), getHeight());

            //Basket 
            g.setColor(new Color(0x9f4f3c));
            g.fillRect(basketX, basketY, basketW, basketH);

            //Star
            Graphics2D g2D = (Graphics2D) g.create();
            int centerX = starX + starWH/2;
            int centerY = starY + starWH/2;
            g2D.rotate(angle, centerX, centerY);
            g2D.drawImage(starIMG, starX, starY, starWH, starWH, this);
            g2D.dispose();
            g2D.drawImage(starIMG, starX, starY, starWH, starWH, this);
            g2D.dispose();

            //Score
            g.setColor(Color.BLACK);
            g.setFont(new Font("Arial", Font.BOLD, 18));
            g.drawString("Score: " + score, 15, 25);
        
        //--- END SCREEN --- 
        } else if (currGameState == gameState.END_SCREEN) {
            g.setColor(new Color(0xef2b41));
            g.fillRect(0, 0, getWidth(), getHeight());

            g.setColor(Color.BLACK);
            g.setFont(font);
            String goText = "WOMP WOMP... GAME OVER";
            g.drawString(goText , getWidth()/2 - metrics.stringWidth(goText)/2, getHeight()/2);
        }
    }

    //--- GAME LOOP ---
    @Override 
    public void actionPerformed(ActionEvent a) {
        if (currGameState == gameState.GAME_SCREEN) {
            starY += starS;
            angle += 0.05;

            Rectangle basketRect = new Rectangle(basketX, basketY, basketW, basketH);
            Rectangle appleRect = new Rectangle(starX, starY, starWH, starWH);

            if (basketRect.intersects(appleRect)) {
                resetApple();
                score++;

                if(score % 5 == 0) {
                    starS++;
                }
            } 

            if (starY > getHeight()){
                currGameState = gameState.END_SCREEN;
            }
        } 
        repaint();
    }

    private void resetApple() {
        starY = 0;
        starX = random.nextInt(Math.max(1, getWidth() - starWH));
    }

    //--- CONTROLS ---
    @Override
    public void keyPressed(KeyEvent k) {
        int key = k.getKeyCode();

        //Move basket left, stopping at the redge
        if(key == KeyEvent.VK_LEFT) {
            basketX = Math.max(0, basketX - 15);
        }

        //Move basket right, stopping at edge
        if(key == KeyEvent.VK_RIGHT) {
            basketX = Math.min(getWidth() - basketW, basketX + 15);
        }

        //Reset the game when the player loses
        if((currGameState == gameState.END_SCREEN || currGameState == gameState.TITLE_SCREEN) && key == KeyEvent.VK_SPACE){
            score = 0;
            starS = 5;
            currGameState = gameState.GAME_SCREEN;
            resetApple();
        }

        repaint();
    }

    @Override 
    public void keyReleased(KeyEvent k) {}

    @Override
    public void keyTyped(KeyEvent k) {}

    public static void main(String[] args) {
        JFrame frame = new JFrame("The Dreamcatcher");
        DreamCatcher game = new DreamCatcher();

        frame.add(game);
        frame.setSize(600, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        game.requestFocusInWindow();
    }
}