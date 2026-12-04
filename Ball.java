import java.awt.*;

public class Ball {
    protected Vector position;
    protected Vector velocity;

    static int ballCount = 0;

    public static Vector upperBoundary;
    public static Vector lowerBoundary;
    
    protected double friction = 0.006;      // find reasonable value
    protected double frictionFormula = 1.0 - Math.pow(1.0 - friction, Lab5.frametime);

    protected double radius = 15;
    protected double diameter = 2 * radius;     // 30
    private double auxiliarySize = (2.0/3) * diameter;      // 20

    protected static final int rimSize = 2;
    protected final Color rimColor = Color.darkGray.darker();
    private static final Color[] colors = { Color.yellow, Color.blue, Color.red, Color.pink, Color.orange, Color.green, Color.magenta}; 
    protected Color primaryColor = Color.gray;
    protected Color auxiliaryColor = Color.gray;
                                                    
    Ball(Vector initialPosition) {
        position = initialPosition;
        velocity = new Vector(0.0, 0.0); 
        ballCount++;
        setColor();
    }
    void setColor() {
        primaryColor = colors[(ballCount - 3) % Table.ballQuota];
        auxiliaryColor = (ballCount - 3 < Table.ballQuota) ? primaryColor : Color.white;
    }
    public double getRadius() {
        return radius;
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
        return this != ball && Vector.distance(position, ball.position) <= diameter;
    }
    boolean isMoving() {    // if velocity is too low ball is considered to be motionless
        return velocity.magnitude() > frictionFormula;
    }
    void move(Ball[] balls) {
        if (!isMoving()) { return;}
        if (detectEdgeCollision()) { edgeCollision();}
        for (Ball ball : balls){
            if (detectBallCollision(ball)) {
                ballCollision(ball);
            }
        }           

        // if (velocity.magnitude() >= 1) velocity = Vector.multiply(1/velocity.magnitude(), velocity);

        position.increase(velocity);      
        velocity.decrease(Vector.multiply(frictionFormula, velocity.normalize()));
    }
    void edgeCollision() {
        // System.out.println("Edge Collision!");
        if (this.position.x - radius <= Ball.upperBoundary.x && Math.signum(velocity.x) < 0) {    // left rim
            this.velocity.x *= (-1);
        } else if (this.position.x + radius >= Ball.lowerBoundary.x && Math.signum(velocity.x) > 0) {  // right rim
            this.velocity.x *= (-1);
        }

        if (this.position.y - radius <= Ball.upperBoundary.y && Math.signum(velocity.y) < 0) {     // top rim
            this.velocity.y *= (-1);
        } else if (this.position.y + radius >= Ball.lowerBoundary.y && Math.signum(velocity.y) > 0) {  // bottom rim
            this.velocity.y *= (-1);
        }
    }
    void ballCollision(Ball ball) {
        // System.out.println("Ball Collision");

        // Elastic collision, equal masses:
        //   n = unit vector from this to ball (collision normal)
        //   j = relative speed along n (> 0 means approaching)
        //   v_this -= j·n,  v_ball += j·n
        Vector n = Vector.multiply( 
            1.0 / Vector.distance(ball.position, this.position),
            Vector.subtract(ball.position, this.position)
        );
        double j = Vector.scalar(Vector.subtract(this.velocity, ball.velocity), n);

        if (j <= 0) return;     // separating
        
        ball.velocity.increase(Vector.multiply(j, n));
        this.velocity.decrease(Vector.multiply(j, n));
    
        // System.out.println("this ball " + this.velocity.x + ", " + this.velocity.y +
        //                     " ball velocity " + ball.velocity.x + ", " + ball.velocity.y);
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
