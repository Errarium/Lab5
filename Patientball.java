import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

public class Patientball extends Ball {
    private boolean isSick;
    private boolean isDead = false;
    private boolean isBuried = false;

    public static int sickCount = 0;
    public static int deathCount = 0;

    public static Vector origo;
    public static Vector boundary;

    private static final double initSpeed = 1.4;
    // private double storedSpeed = 0;

    private final double INIT_SICK_PROB = 0.3;  // 1 alla startar sjuka
    private double GET_WELL_PROB = 0.1;   // 1 alltid frisk
    private double DIE_PROB = 0.2;        // 1 alltid död
    private double INFECT_PROB = 0.6;     // 1 smittar alltid

    private final double rimRecovery = 0.02;
    private final double healthDecay = 0.08;
    private final double infectionExposure = 0.015;

    Patientball(Vector initialPosition, int index) {
        super(initialPosition, index);
        super.radius = 10;
        super.diameter = 20;
        super.friction = 0.0;
        super.frictionFormula = 0.0;
        super.velocity = new Vector(initSpeed * 2 * (Math.random() - 0.5), initSpeed * 2 * (Math.random() - 0.5));
    
        isSick = (Math.random() <= INIT_SICK_PROB);
        if(isSick) sickCount++;
        setColor();
    }

    boolean isInfected() {
        return isSick;
    }
    boolean isAlive() {
        return !isDead;
    }
    boolean inCoffin() {
        return isBuried;
    }

    private void die() {
        if (!isSick || isDead) return;
        isDead = true; deathCount++;
        isSick = false; sickCount--;
    
        setColor();
    }
    void bury() {
        if (isDead) isBuried = true;
    }
    private void recover() {
        if (!isSick || isDead) return;
        isSick = false;
        sickCount--;
        setColor();
    }
    void contaminate() {
        if(!isDead && !isSick) {
            isSick = (new Random().nextDouble() <= INFECT_PROB);
            if(isSick) sickCount++;
            else INFECT_PROB += infectionExposure;
            setColor();
        }
    }

    @Override 
    void setColor() {
        super.primaryColor = (isDead) ? Color.black : (isSick) ? Color.red : Color.white;
    }

    @Override 
    public boolean isMoving() {
        return velocity.magnitude() > 0.0;
    }
    
    @Override 
    public boolean detectEdgeCollision() {
        return Vector.distance(position, origo) + this.radius >= Math.sqrt(boundary.x * boundary.y);
    }
    @Override 
    void edgeCollision() {
        if (isDead) return;
        
        // bounce on edge physics
        Vector n = Vector.subtract(position, origo).normalize();   // outward normal
        double vn = Vector.scalar(velocity, n);
        if (vn > 0) velocity.decrease(Vector.multiply(2 * vn, n));  // reflect only if moving outward

        if (Math.random() <= DIE_PROB) die();
        
        else if (Math.random() <= GET_WELL_PROB) recover();

        if (isSick) GET_WELL_PROB += rimRecovery; 
 
        // System.out.println("Edge Collision!");
    }
    @Override
    void ballCollision(Ball ball) {
        if (!(ball instanceof Patientball)) return;
        Patientball other = (Patientball) ball;

        // Elastic collision, equal masses:
        // n = unit vector from this to ball (collision normal)
        // j = relative speed along n ( >0 is approaching)
        // v_this -= j·n, v_ball += j·n
        Vector n = Vector.multiply(
                1.0 / Vector.distance(other.position, this.position),
                Vector.subtract(other.position, this.position));
        double j = Vector.scalar(Vector.subtract(this.velocity, other.velocity), n);

        if (j <= 0) return; // separating
        
        if (!other.isAlive()) {
            this.velocity.decrease(Vector.multiply(2 * j, n));
            other.bury();
            
        } else if (isSick && Math.random() <= DIE_PROB) {
            other.velocity.increase(Vector.multiply(2 * j, n));
            die();
            bury();

        } else if (other.isAlive() && !this.isDead) {
            other.velocity.increase(Vector.multiply(j, n));
            this.velocity.decrease(Vector.multiply(j, n));

            if(other.isInfected() || this.isSick) DIE_PROB += healthDecay;
        }
        if (!other.isAlive()) return;
        else if (Math.random() <= GET_WELL_PROB) recover();
        else if(isSick) other.contaminate();

        // System.out.println("Ball Collision!");
    }
    @Override
    void move(ArrayList<Ball> balls) {
        if (!isMoving()) {
            return;
        }

        if (detectEdgeCollision()) {
            edgeCollision();
        }

        for (Ball ball : balls) {
            if (detectBallCollision(ball)) {
                ballCollision(ball);
            }
        }

        if (isDead) return;
        position.increase(velocity);
        velocity.decrease(Vector.multiply(frictionFormula, velocity.normalize()));
    }
    @Override 
    public boolean detectHole(Vector hole) {
        return false;
    }
    @Override 
    void paint(Graphics2D g2D) {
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
    }
}
