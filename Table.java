import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

  // Table contains: constants for graphics and instance variables relating to the balls. 
 // Each time the timer is triggered one frame of the simulation is performed and subsequently rendered. 
// The table automatically pauses the global timer in Lab5 after each sequence of simulations has finished.

public class Table extends JPanel implements ActionListener {
    private static final int tableWidth = 300;
    private static final int tableHeight = 500;

    private final Color outsideTableColor = Color.black;
    private static final int padding = 50;
    private final Color edgeColor = Color.lightGray;
    private final int edgeThickness = 2;
    private final int tableThickness = 5;
    private static final Vector[] holePositions = {
        new Vector(padding, padding),                                   // top left
        new Vector(padding, padding + (tableHeight / 2)),               // mid left
        new Vector(padding, padding + tableHeight),                     // bot left
        new Vector(padding + tableWidth, padding),                      // top right
        new Vector(padding + tableWidth,padding + (tableHeight / 2)),   // mid right
        new Vector(padding + tableWidth, padding + tableHeight),        // bot right
    };
    private static final int holeRadius = 20;
    private final Color holeColor = Color.black;
    private final Color matColor = Color.green.darker();

    private Cueball cueball;
    private Blackball blackball;
    static final int ballQuota = 7;

    // private Ball[] firstSet = new Ball[ballQuota];
    // private Ball[] secondSet = new Ball[ballQuota];

    // private Ball[] balls = new Ball[2 + 2 * ballQuota];
    private ArrayList<Ball> balls = new ArrayList<Ball>();
    
    public static GameManager gm;
            
    Table() {
        setPreferredSize(new Dimension(
            2 * padding + edgeThickness + tableWidth,
            2 * padding + edgeThickness + tableHeight)
        );

        Ball.upperBoundary = new Vector(
            padding - tableThickness * edgeThickness + edgeThickness, 
            padding- tableThickness * edgeThickness + edgeThickness
        );
        Ball.lowerBoundary = new Vector(
            padding + tableWidth + tableThickness * edgeThickness - edgeThickness, 
            padding + tableHeight + tableThickness * edgeThickness - edgeThickness
        );
        // Ball.table = this;

        initBalls();

        gm = new GameManager();  
    }

    public static Vector[] getHoles() {
        return holePositions;
    }
    public static int getHoleSize() {
        return holeRadius;
    }

    private void initBalls() { 
        cueball = new Cueball(
            new Vector(
                padding + tableWidth / 2,
                padding + 3 * tableHeight / 4
            )
        );
        // attach mouse-event-listeners to cueball
        addMouseListener(cueball);
        addMouseMotionListener(cueball);

        // balls[0] = cueball;
        // System.out.println("Placing queball: index 1");
        balls.add(cueball);
        System.out.println("Placing queball with index: " + cueball.getIndex());

        blackball = new Blackball(
            new Vector(
                padding + tableWidth / 2,
                padding + tableHeight / 4
            )
        );

        // balls[1] = blackball;
        // System.out.println("Placing blackball: index 2");
        balls.add(blackball);
        System.out.println("Placing blackball with index: " + blackball.getIndex());

        // for (int i = 0; i < ballQuota; i++) {            
        //     Boolean validPosition = false;
        //     Vector initialPosition = new Vector(0.0,0.0);
        //     Ball newBall = new Ball(initialPosition);

        //     while (!validPosition) {
        //         newBall.updatePosition(new Vector(
        //             padding + newBall.getRadius() + (tableWidth - 2 * newBall.getRadius()) * Math.random(), 
        //             padding + newBall.getRadius() + (tableHeight - 2 * newBall.getRadius()) * Math.random()
        //         ));

        //         validPosition = true;
        //         for (int j = 0; j < 2 + i; j++) {
        //             if (newBall.detectBallCollision(balls[j])) { 
        //                 validPosition = false; 
        //                 break; 
        //             }
        //         }
        //     }
        //     firstSet[i] = newBall;
        //     balls[2 + i] = newBall;
        //     System.out.println("Placing ball " + Ball.ballCount);
        // }
        // for (int i = 0; i < ballQuota; i++) {            
        //     Boolean validPosition = false;
        //     Vector initialPosition = new Vector(0.0,0.0);
        //     Ball newBall = new Ball(initialPosition);

        //     while (!validPosition) {
        //         newBall.updatePosition(new Vector(
        //             padding + newBall.getRadius() + (tableWidth - 2 * newBall.getRadius()) * Math.random(), 
        //             padding + newBall.getRadius() + (tableHeight - 2 * newBall.getRadius()) * Math.random()
        //         ));

        //         validPosition = true;
        //         for (int j = 0; j < 2 + ballQuota + i; j++) {
        //             if (newBall.detectBallCollision(balls[j])) { 
        //                 validPosition = false; 
        //                 break; 
        //             }
        //         }
        //     }
        //     secondSet[i] = newBall;
        //     balls[2 + ballQuota + i] = newBall;
        //     System.out.println("Placing ball " + Ball.ballCount);
        // }
        for (int i = 2; i < 2 + ballQuota * 2; i++) {
            Boolean validPosition = false;
            Vector initialPosition = new Vector(0.0,0.0);
            Ball newBall = new Ball(initialPosition);
            while (!validPosition) {
                newBall.updatePosition(new Vector(
                    padding + newBall.getRadius() + (tableWidth - 2 * newBall.getRadius()) * Math.random(), 
                    padding + newBall.getRadius() + (tableHeight - 2 * newBall.getRadius()) * Math.random()
                ));

                validPosition = true;
                for (Ball ball : balls) {
                    if (newBall.detectBallCollision(ball)) { 
                        validPosition = false; 
                        break; 
                    }
                    for (Vector hole : holePositions) {     // fix this later
                        if (Vector.distance(ball.position, hole) < (holeRadius + ball.getRadius())) { 
                            validPosition = false; 
                            break; 
                        }
                    }
                }
            }
            newBall.setIndex(i);
            balls.add(newBall);
            System.out.println("Placing ball with index: " + newBall.getIndex());
        }
    }
    
    public void actionPerformed(ActionEvent e) {          // Linked with Timer event
        for (Ball ball : balls) { 
            if (ball.hasFallen()) {
                if (ball == blackball) { gm.endGame();} 
                if (balls.size() == 2 + 2 * ballQuota) {
                    gm.assignPlayerSets(ball.getIndex());
                }      
                
                gm.scorePlayer(ball.getIndex());
                balls.remove(ball.getIndex());
                System.out.println("Ball " + ball.getIndex() + " Fall!");
            }

            if (balls.contains(ball)) ball.move(balls); 
        }
        repaint();

        gm.checkGameState();

        if (!detectMovement()) {
            Lab5.pause(Lab5.ballTimer);
            if (balls.contains(cueball)) placeQueball();
        } 
    }
    private boolean detectMovement() {
        for (Ball ball : balls) if (ball.isMoving()) return true;
        return false;
    }

    void placeQueball() {
        return ;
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
            padding - edgeThickness * tableThickness, 
            padding - edgeThickness * tableThickness, 
            tableWidth + 2 * edgeThickness * tableThickness, 
            tableHeight + 2 * edgeThickness * tableThickness
        );
        for (Vector holePos : holePositions) {
            g2D.fillOval(
                (int) holePos.x - (holeRadius + edgeThickness), 
                (int) holePos.y - (holeRadius + edgeThickness), 
                (int) 2 * (holeRadius + edgeThickness), 
                (int) 2 * (holeRadius + edgeThickness)
            );
        }

        // draw mat
        g2D.setColor(matColor);
        g2D.fillRect(
            padding - tableThickness * edgeThickness + edgeThickness, 
            padding - tableThickness * edgeThickness + edgeThickness, 
            tableWidth + 2 * (tableThickness * edgeThickness - edgeThickness), 
            tableHeight + 2 * (tableThickness * edgeThickness - edgeThickness)
        );

        // draw holes
        g2D.setColor(holeColor);
        for (Vector holePos : holePositions) {
            g2D.fillOval(
                (int) holePos.x - holeRadius, 
                (int) holePos.y -holeRadius, 
                (int) 2 * holeRadius, 
                (int) 2 * holeRadius
            );
        }

        // draw balls
        for (Ball ball : balls) {
            ball.paint(g2D);
        }
    }
}