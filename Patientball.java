import java.awt.*;
import java.util.Random;

public class Patientball extends Ball {
    private boolean isSick;
    private boolean isDead = false;
    private boolean isBuried = false;

    public static int sickCount = 0;
    public static int deathCount = 0;

    public static Vector origo;
    public static Vector boundary;

    private static final double initSpeed = 3.0;
    private double storedSpeed = 0;

    final double INIT_SICK_PROB = 0.3;  // 1 alla startar sjuka
    final double GET_WELL_PROB = 0.1;   // 1 alltid frisk
    final double DIE_PROB = 0.1;        // 1 alltid död
    final double INFECT_PROB = 0.9;     // 1 smittar alltid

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

    boolean isAlive() {
        return !isDead;
    }
    boolean aboveGround() {
        return !isBuried;
    }
    void bury() {
        if (isDead) {
            this.isBuried = true;
        }
    }
    void contaminate() {
        if(!isDead && !isSick) {
            isSick = (new Random().nextDouble() <= INFECT_PROB);
            if(isSick) sickCount++;
            setColor();
        }
    }

    @Override 
    void setColor() {
        super.primaryColor = (isDead) ? Color.black : (isSick) ? Color.red : Color.white;
    }

    @Override 
    public boolean isMoving() {
        return !isDead;
    }
    
    @Override 
    public boolean detectEdgeCollision() {
        return Vector.distance(position, origo) + this.radius >= Math.sqrt(boundary.x * boundary.y);
    }
    @Override 
    void edgeCollision() {
        // System.out.println("Edge Collision!");
        Vector n = Vector.subtract(position, origo).normalize();   // outward normal
        double vn = Vector.scalar(velocity, n);
        if (vn > 0) velocity.decrease(Vector.multiply(2 * vn, n));  // reflect only if moving outward

        if (isDead || !isSick) {
            return;
        } else if (Math.random() <= DIE_PROB) {
            isDead = true;
            isSick = false;
            sickCount--;
            deathCount++;
            // storedSpeed = velocity.magnitude();
            // velocity = Vector.multiply(0, velocity);
        } else if (Math.random() < GET_WELL_PROB){
            isSick = false;
            sickCount--;
        }
        setColor();
    }
    @Override
    void ballCollision(Ball ball){
        if (!(ball instanceof Patientball)) return;
        Patientball pball = (Patientball) ball;

        if (isDead) {
            return;
        } else if (Math.random() <= DIE_PROB) {
            isDead = true;
            isSick = false;
            sickCount--;
            deathCount++;
        } else if (Math.random() < GET_WELL_PROB){
            isSick = false;
            sickCount--;
        } else {
            pball.contaminate();  
        }
        setColor();

        // Elastic collision, equal masses:
        // n = unit vector from this to ball (collision normal)
        // j = relative speed along n (> 0 means approaching)
        // v_this -= j·n, v_ball += j·n
        Vector n = Vector.multiply(
                1.0 / Vector.distance(pball.position, this.position),
                Vector.subtract(pball.position, this.position));
        double j = Vector.scalar(Vector.subtract(this.velocity, pball.velocity), n);

        if (j <= 0) return; // separating

        
        if (pball.isAlive()) {
            ball.velocity.increase(Vector.multiply(j, n));
            this.velocity.decrease(Vector.multiply(j, n));
        } else {
            pball.bury();
            this.velocity.decrease(Vector.multiply(2 * j, n));
        }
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
