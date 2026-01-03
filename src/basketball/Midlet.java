package basketball;

import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;

/**
 * @author techs
 */
public class Midlet extends MIDlet {
    
    private Display display;
    private BallCanvas gameCanvas;

    public void startApp() {
        display = Display.getDisplay(this);
        gameCanvas = new BallCanvas();
        display.setCurrent(gameCanvas);
        gameCanvas.startGame();
        System.out.println("Bouncing Ball Simulator started!");
    }
    
    public void pauseApp() {
        if (gameCanvas != null) {
            gameCanvas.pauseGame();
        }
        System.out.println("Game paused");
    }
    
    public void destroyApp(boolean unconditional) {
        if (gameCanvas != null) {
            gameCanvas.stopGame();
        }
        System.out.println("Game destroyed");
    }
}

/**
 * Game Canvas for the Bouncing Ball Simulator
 */
class BallCanvas extends Canvas implements Runnable, CommandListener {
    
    // Physics constants
    private static final double GRAVITY = 0.5;  // Gravity acceleration
    private static final double FRICTION = 0.98; // Air resistance/friction
    private static final double BOUNCE_DAMPING = 0.85; // Energy loss on bounce
    private static final double PUSH_FORCE = 3.0; // Force applied by arrow keys
    
    // Ball properties
    private double ballX, ballY;           // Position
    private double velocityX, velocityY;   // Velocity
    private int ballRadius = 20;            // Ball size
    private int ballColor = 0x0000FF;      // Blue color
    
    // Screen properties
    private int screenWidth, screenHeight;
    
    // Game control
    private Thread gameThread;
    private boolean gameRunning = false;
    private Command exitCommand;
    
    // Input tracking
    private boolean[] keyPressed = new boolean[256];
    
    public BallCanvas() {
        // Set up canvas properties
        setFullScreenMode(true);
        screenWidth = getWidth();
        screenHeight = getHeight();
        
        // Initialize ball position (center of screen)
        ballX = screenWidth / 2.0;
        ballY = screenHeight / 2.0;
        velocityX = 0;
        velocityY = 0;
        
        // Create exit command
        exitCommand = new Command("Exit", Command.EXIT, 1);
        addCommand(exitCommand);
        setCommandListener(this);
        
        System.out.println("Canvas initialized: " + screenWidth + "x" + screenHeight);
    }
    
    public void startGame() {
        gameRunning = true;
        gameThread = new Thread(this);
        gameThread.start();
    }
    
    public void pauseGame() {
        gameRunning = false;
    }
    
    public void stopGame() {
        gameRunning = false;
        if (gameThread != null) {
            try {
                gameThread.join();
            } catch (InterruptedException e) {
                // Ignore
            }
        }
    }
    
    public void run() {
        long lastTime = System.currentTimeMillis();
        
        while (gameRunning) {
            long currentTime = System.currentTimeMillis();
            long deltaTime = currentTime - lastTime;
            
            if (deltaTime >= 16) { // ~60 FPS
                updatePhysics();
                repaint();
                lastTime = currentTime;
            }
            
            try {
                Thread.sleep(1);
            } catch (InterruptedException e) {
                break;
            }
        }
    }
    
    private void updatePhysics() {
        // Handle keyboard input for ball control
        handleInput();
        
        // Apply gravity
        velocityY += GRAVITY;
        
        // Apply friction (air resistance)
        velocityX *= FRICTION;
        velocityY *= FRICTION;
        
        // Update position
        ballX += velocityX;
        ballY += velocityY;
        
        // Collision detection with walls
        // Left and right walls
        if (ballX - ballRadius <= 0) {
            ballX = ballRadius;
            velocityX = -velocityX * BOUNCE_DAMPING;
        } else if (ballX + ballRadius >= screenWidth) {
            ballX = screenWidth - ballRadius;
            velocityX = -velocityX * BOUNCE_DAMPING;
        }
        
        // Top and bottom walls
        if (ballY - ballRadius <= 0) {
            ballY = ballRadius;
            velocityY = -velocityY * BOUNCE_DAMPING;
        } else if (ballY + ballRadius >= screenHeight) {
            ballY = screenHeight - ballRadius;
            velocityY = -velocityY * BOUNCE_DAMPING;
            
            // Additional damping when hitting bottom (like a real ball)
            if (Math.abs(velocityY) < 0.5) {
                velocityY = 0; // Stop micro-bounces
            }
        }
    }
    
    private void handleInput() {
        // Arrow keys or numeric keypad controls
        // Left arrow or 4 key
        if (keyPressed[KEY_NUM4] || keyPressed[Canvas.LEFT]) {
            velocityX -= PUSH_FORCE;
        }
        
        // Right arrow or 6 key  
        if (keyPressed[KEY_NUM6] || keyPressed[Canvas.RIGHT]) {
            velocityX += PUSH_FORCE;
        }
        
        // Up arrow or 2 key
        if (keyPressed[KEY_NUM2] || keyPressed[Canvas.UP]) {
            velocityY -= PUSH_FORCE;
        }
        
        // Down arrow or 8 key
        if (keyPressed[KEY_NUM8] || keyPressed[Canvas.DOWN]) {
            velocityY += PUSH_FORCE;
        }
    }
    
    protected void paint(Graphics g) {
        // Clear screen with black background
        g.setColor(0x000000);
        g.fillRect(0, 0, screenWidth, screenHeight);
        
        // Draw ball
        g.setColor(ballColor);
        g.fillArc((int)(ballX - ballRadius), (int)(ballY - ballRadius), 
                  ballRadius * 2, ballRadius * 2, 0, 360);
        
        // Draw ball highlight for 3D effect
        g.setColor(0x8888FF);
        g.fillArc((int)(ballX - ballRadius/2), (int)(ballY - ballRadius/2), 
                  ballRadius, ballRadius, 0, 360);
        
        // Draw instructions
        g.setColor(0xFFFFFF);
        g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        g.drawString("Use 2,4,6,8 or arrow keys", 5, 15, Graphics.TOP | Graphics.LEFT);
        g.drawString("Made by Huzefa Sabir using GitHub Copilot", 5, 30, Graphics.TOP | Graphics.LEFT);
        
        // Draw physics info
        g.drawString("Velocity: " + (int)Math.sqrt(velocityX*velocityX + velocityY*velocityY), 
                    5, screenHeight - 30, Graphics.TOP | Graphics.LEFT);
        g.drawString("Pos: " + (int)ballX + "," + (int)ballY, 
                    5, screenHeight - 15, Graphics.TOP | Graphics.LEFT);
    }
    
    protected void keyPressed(int keyCode) {
        if (keyCode >= 0 && keyCode < keyPressed.length) {
            keyPressed[keyCode] = true;
        }
        
        // Handle game action keys
        int gameAction = getGameAction(keyCode);
        if (gameAction != 0 && gameAction < keyPressed.length) {
            keyPressed[gameAction] = true;
        }
        
        // Reset ball position with center key (5) or fire key
        if (keyCode == KEY_NUM5 || gameAction == Canvas.FIRE) {
            ballX = screenWidth / 2.0;
            ballY = screenHeight / 2.0;
            velocityX = 0;
            velocityY = 0;
        }
    }
    
    protected void keyReleased(int keyCode) {
        if (keyCode >= 0 && keyCode < keyPressed.length) {
            keyPressed[keyCode] = false;
        }
        
        // Handle game action keys
        int gameAction = getGameAction(keyCode);
        if (gameAction != 0 && gameAction < keyPressed.length) {
            keyPressed[gameAction] = false;
        }
    }
    
    public void commandAction(Command c, Displayable d) {
        if (c == exitCommand) {
            stopGame();
            // Get parent MIDlet and destroy it
            Display.getDisplay(null).getCurrent();
            // Note: In a real implementation, you'd need a reference to the MIDlet
            System.out.println("Exit requested");
        }
    }
}