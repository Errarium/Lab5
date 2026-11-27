import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

  // Table contains: constants for graphics and instance variables relating to the balls. 
 // Each time the timer is triggered one frame of the simulation is performed and subsequently rendered. 
// The table automatically pauses the global timer in Lab5 after each sequence of simulations has finished.

public class Table extends JPanel implements ActionListener{
    private final int tableWidth = 300;
    private final int tableHeight = 500;

    private final Color outsideTableColor = Color.black;
    private final int padding = 50;
    private final Color edgeColor = Color.lightGray;
    private final int edgeThickness = 2;
    private final Color matColor = Color.green.darker();

    private Cueball cueball;
    private Blackball blackball;
    static final int ballQuota = 7;
    private Ball[] playerOneBalls = new Ball[ballQuota];
    private Ball[] playerTwoBalls = new Ball[ballQuota];
    private Ball[] balls = new Ball[2 + 2 * ballQuota];
        
    Table() {
        setPreferredSize(new Dimension(
            2 * padding + edgeThickness + tableWidth,
            2 * padding + edgeThickness + tableHeight)
        );

        initBalls();        
    }

    private void initBalls(){ 
        Ball.upperBoundary = new Vector(padding, padding);
        Ball.lowerBoundary = new Vector(padding + tableWidth, padding + tableHeight);

        cueball = new Cueball(
            new Vector(
                padding + tableWidth / 2,
                padding + 3 * tableHeight / 4
            )
        );
        // attach mouse-event-listeners to cueball
        addMouseListener(cueball);
        addMouseMotionListener(cueball);

        balls[0] = cueball;

        blackball = new Blackball(
            new Vector(
                padding + tableWidth / 2,
                padding + tableHeight / 4
            )
        );

        balls[1] = blackball;

        for (int i = 0; i < ballQuota; i++) {            
            Boolean validPosition = false;
            Vector initialPosition = Vector.ZERO;
            Ball newBall = new Ball(initialPosition);

            while (!validPosition) {
                newBall.updatePosition(new Vector(
                    padding + Ball.radius + (tableWidth - Ball.diameter) * Math.random(), 
                    padding + Ball.radius + (tableHeight - Ball.diameter) * Math.random()
                ));

                validPosition = true;
                for (int j = 0; j < 2 + i; j++) {
                    if (newBall.detectBallCollision(balls[j])) { 
                        validPosition = false; 
                        break; 
                    }
                }
                System.out.println("Placing ball " + Ball.ballCount);
            }
            playerOneBalls[i] = newBall;
            balls[2 + i] = newBall;
        }

        for (int i = 0; i < ballQuota; i++) {            
            Boolean validPosition = false;
            Vector initialPosition = Vector.ZERO;
            Ball newBall = new Ball(initialPosition);

            while (!validPosition) {
                newBall.updatePosition(new Vector(
                    padding + Ball.radius + (tableWidth - Ball.diameter) * Math.random(), 
                    padding + Ball.radius + (tableHeight - Ball.diameter) * Math.random()
                ));

                validPosition = true;
                for (int j = 0; j < 2 + ballQuota + i; j++) {
                    if (newBall.detectBallCollision(balls[j])) { 
                        validPosition = false; 
                        break; 
                    }
                }
                System.out.println("Placing ball " + Ball.ballCount);
            }
            playerTwoBalls[i] = newBall;
            balls[2 + ballQuota + i] = newBall;
        }

        // for (int i = 0; i < ballQuota; i++) {
        //     playerTwoBalls[i] = new Ball(
        //         new Vector(
        //             padding + Ball.radius + (tableWidth - Ball.diameter) * Math.random(), 
        //             padding + Ball.radius + (tableHeight - Ball.diameter) * Math.random()
        //         )
        //     );
        //     if (cueball.detectBallCollision(playerTwoBalls[i])) i--;
        //     else if (blackball.detectBallCollision(playerTwoBalls[i])) i--;
        //     else for (int j = 0; j < ballQuota; j++) {
        //         if (playerOneBalls[j].detectBallCollision(playerTwoBalls[i])) {
        //             i--;
        //             break;
        //         }
        //     }
        //     for (int j = 0; j < i - 1; j++) {
        //         if (playerTwoBalls[j].detectBallCollision(playerTwoBalls[i])) {
        //             i--;
        //             break;
        //         }
        //     }
        // }
        
        // for (int i = 0; i < balls.length; i++) {
        //     if (i < ballQuota) { balls[i] = playerOneBalls[i];}
        //     else if ( i == ballQuota) { balls[i] = blackball;}
        //     else if (i > ballQuota && i < 1 + 2 * ballQuota) { balls[i] = playerTwoBalls[i - (ballQuota + 1)];}
        //     else if ( i == 1 + 2 * ballQuota) { balls[i] = cueball;}
        // }
    }
    
    public void actionPerformed(ActionEvent e) {          // Linked with Timer event
        for (Ball ball : balls) {
            if (ball.isMoving()) ball.move(balls);
        }
        repaint();

        checkGameState();

        if (!detectMovement()) {
            Lab5.pause();
        }
    }
    private boolean detectMovement(){
        for (Ball b : balls) if (b.isMoving()) return true;
        return false;
    }

    private void checkGameState(){
        return;
    }

    public void paintComponent(Graphics graphics) {
        setBackground(outsideTableColor);

        super.paintComponent(graphics);
        Graphics2D g2D = (Graphics2D) graphics;

        g2D.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING, 
            RenderingHints.VALUE_ANTIALIAS_ON
        ); // smoother graphics

        // draw edge
        g2D.setColor(edgeColor);
        g2D.fillRect(
            padding - edgeThickness, 
            padding - edgeThickness, 
            tableWidth + 2 * edgeThickness, 
            tableHeight + 2 * edgeThickness
        );

        // draw mat
        g2D.setColor(matColor);
        g2D.fillRect(
            padding, 
            padding, 
            tableWidth, 
            tableHeight
        );

        // draw balls
        for (Ball ball : balls) {
            ball.paint(g2D);
        }
    }
}