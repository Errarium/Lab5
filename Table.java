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
            new Vector(padding + tableWidth, padding + (tableHeight / 2)),  // mid right
            new Vector(padding + tableWidth, padding + tableHeight),        // bot right
    };
    private static final int holeRadius = 20;
    private final Color holeColor = Color.black;
    private final Color matColor = Color.green.darker();

    private Cueball cueball;
    private Blackball blackball;
    static final int ballQuota = 7;

    private ArrayList<Ball> balls = new ArrayList<Ball>();

    public static GameManager gm;

    Table() {
        setPreferredSize(
            new Dimension(
                2 * padding + edgeThickness + tableWidth,
                2 * padding + edgeThickness + tableHeight
            )
        );

        Ball.upperBoundary = new Vector(
            padding - tableThickness * edgeThickness + edgeThickness,
            padding - tableThickness * edgeThickness + edgeThickness
        );
        Ball.lowerBoundary = new Vector(
            padding + tableWidth + tableThickness * edgeThickness - edgeThickness,
            padding + tableHeight + tableThickness * edgeThickness - edgeThickness
        );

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

        balls.add(cueball);
        System.out.println("Placing queball with index: " + cueball.getIndex());

        blackball = new Blackball(
            new Vector(
                padding + tableWidth / 2,
                padding + tableHeight / 4
            )
        );

        balls.add(blackball);
        System.out.println("Placing blackball with index: " + blackball.getIndex());

        for (int i = 1; i < 2 + ballQuota * 2; i++) {
            if (i == 8) continue;

            Boolean validPosition = false;
            Vector initialPosition = new Vector(0.0, 0.0);
            Ball newBall = new Ball(initialPosition, i);
            while (!validPosition) {
                newBall.updatePosition(
                    new Vector(
                        padding + newBall.getRadius() + (tableWidth - 2 * newBall.getRadius()) * Math.random(),
                        padding + newBall.getRadius() + (tableHeight - 2 * newBall.getRadius()) * Math.random()
                    )
                );

                validPosition = true;
                for (Vector hole : holePositions) {
                    if (Vector.distance(newBall.position, hole) < (holeRadius + newBall.getRadius())) {
                        validPosition = false;
                        break;
                    }
                }
                if (validPosition) {
                    for (Ball ball : balls) {
                        if (newBall.detectBallCollision(ball)) {
                            validPosition = false;
                            break;
                        }
                    }
                }
            }
            balls.add(newBall);
            System.out.println("Placing ball with index: " + newBall.getIndex());
        }
    }

    public void actionPerformed(ActionEvent e) { // Linked with Timer event
        for (int index = 0; index < balls.size(); index++) {
            Ball ball = balls.get(index);
            if (ball.hasFallen()) {
                if (ball == blackball) {
                    gm.endGame();
                }
                if (!gm.checkAssignedSets()) {
                    gm.assignPlayerSets(ball.getIndex());
                }

                gm.scorePlayer(ball.getIndex());
                balls.remove(index);
                System.out.println("Ball " + ball.getIndex() + " Fall!");
                index--;
            } else {
                ball.move(balls);
            }
        }
        repaint();

        if (!detectMovement()) {
            Lab5.pause(Lab5.ballTimer);
            // gm.checkGameState();
            if (!balls.contains(cueball))
                placeCueball();
        }
    }

    private boolean detectMovement() {
        for (Ball ball : balls)
            if (ball.isMoving())
                return true;
        return false;
    }

    void placeCueball() {
        System.out.println("Place cueball");
    }

    public void paintComponent(Graphics graphics) {
        setBackground(outsideTableColor);

        super.paintComponent(graphics);
        Graphics2D g2D = (Graphics2D) graphics;

        // smoother graphics
        g2D.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        ); 

        // draw edge
        g2D.setColor(edgeColor);
        g2D.fillRect(
                padding - edgeThickness * tableThickness,
                padding - edgeThickness * tableThickness,
                tableWidth + 2 * edgeThickness * tableThickness,
                tableHeight + 2 * edgeThickness * tableThickness);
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
                (int) holePos.y - holeRadius,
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