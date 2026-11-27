import java.awt.*;

public class Ball {
    protected Vector position;
    protected Vector velocity;

    protected static final double radius = 15;
    protected static final double diameter = 2 * radius;     // 30

    private final int rimSize = 2;
    private final Color rimColor = Color.darkGray.darker();
    static Color[] colors = {
        Color.yellow, Color.blue, Color.red, Color.pink, Color.orange, Color.green, Color.magenta
    }; 
    static int ballCount = 0;
    Color primaryColor = Color.gray;
    Color auxiliaryColor = Color.gray;
    private static final double auxiliarySize = (2.0/3) * diameter;      // 20

    public static Vector upperBoundary;
    public static Vector lowerBoundary;

    private final double friction = 0.006;      // find reasonable value
    private final double frictionFormula = 1.0 - Math.pow(1.0 - friction, Lab5.frametime);
                                                    
    Ball(Vector initialPosition) {
        position = initialPosition;
        velocity = Vector.ZERO; 
        ballCount++;
        setColor();
    }
    void setColor(){
        primaryColor = colors[(ballCount - 3) % Table.ballQuota];
        auxiliaryColor = (ballCount - 3 < Table.ballQuota) ? primaryColor : Color.white;
    }

    void updatePosition(Vector newPos) {
        position = newPos;
    }
    
    boolean detectEdgeCollision() {
        return this.position.x - radius <= Ball.upperBoundary.x 
            || this.position.y - radius <= Ball.upperBoundary.y 
            || this.position.x + radius >= Ball.lowerBoundary.x 
            || this.position.y + radius >= Ball.lowerBoundary.y 
        ;
    }
    boolean detectBallCollision(Ball ball) {
        return this != ball && (int)(Vector.distance(this.position, ball.position) + 0.5) <= diameter;
    }
    boolean isMoving() {    // if velocity is too low ball is considered to be motionless
        return velocity.magnitude() > frictionFormula;
    }
    void move(Ball[] balls) {
        if (!isMoving()) { return;}
        else if (detectEdgeCollision()){
            edgeCollision();
        }
        // else {
        //     for (Ball ball : balls){
        //         if (detectBallCollision(ball)){
        //             ballCollision(ball);
        //         }
        //     }           
        // }

        // if (velocity.magnitude() >= 1) velocity = Vector.multiply(1/velocity.magnitude(), velocity);

        position.increase(velocity);      
        velocity.decrease(Vector.multiply(frictionFormula, velocity.normalize()));
    }
    void edgeCollision(){
        System.out.println("Edge Collision!");
        if (this.position.x - radius <= Ball.upperBoundary.x && Math.signum(velocity.x) < 0){     // left rim
            this.velocity.x *= (-1);
        } else if (this.position.x + radius >= Ball.lowerBoundary.x && Math.signum(velocity.x) > 0){   // right rim
            this.velocity.x *= (-1);
        }

        if (this.position.y - radius <= Ball.upperBoundary.y && Math.signum(velocity.y) < 0){      // top rim
            this.velocity.y *= (-1);
        } else if (this.position.y + radius >= Ball.lowerBoundary.y && Math.signum(velocity.y) > 0){   // bottom rim
            this.velocity.y *= (-1);
        }
    }
    void ballCollision(Ball ball){
        System.out.println("Ball Collision");
        Vector impactDirection = Vector.multiply(
            // 1/(Math.sqrt(
            //     (ball.position.x - this.position.x) * (ball.position.x - this.position.x) +
            //     (ball.position.y - this.position.y) * (ball.position.y - this.position.y)
            // )), 
            1/ Vector.distance(ball.position, this.position),
            Vector.subtract(ball.position, this.position)
        );
        double impactMagnitude = (this.velocity.x * impactDirection.x + this.velocity.y * impactDirection.y) -
                                 (ball.velocity.x * impactDirection.x + ball.velocity.y * impactDirection.y);

        ball.velocity.increase(Vector.multiply(impactMagnitude / 2, impactDirection));
        this.velocity.decrease(Vector.multiply(impactMagnitude / 2, impactDirection));
    }
    
    void paint(Graphics2D g2D) {
        // first fill a black circle
        g2D.setColor(rimColor);
        g2D.fillOval(
            (int) (position.x - radius + 0.5),
            (int) (position.y - radius + 0.5),
            (int) diameter,
            (int) diameter
        );
        // then a smaller circle of proper color inside, this gives a nice thick border
        g2D.setColor(primaryColor);
        g2D.fillOval(
            (int) (position.x - radius + 0.5 + rimSize),
            (int) (position.y - radius + 0.5 + rimSize),
            (int) (diameter - 2 * rimSize),
            (int) (diameter - 2 * rimSize)
        );
        // lastly a third circle of white in the middle if the ball belongs to the second player
        g2D.setColor(auxiliaryColor);
        g2D.fillOval(
            (int) (position.x - auxiliarySize / 2 + 0.5 + rimSize),
            (int) (position.y - auxiliarySize / 2 + 0.5 + rimSize),
            (int) auxiliarySize - 2 * rimSize,
            (int) auxiliarySize - 2 * rimSize
        );
    }
}
