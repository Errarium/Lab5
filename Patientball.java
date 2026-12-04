import java.awt.*;
import java.util.Random;

public class Patientball extends Ball {
    private boolean isSick;
    private boolean isDead;

    public static int sickCount = 0;
    public static int deadCount = 0;

    public static Vector origo;
    public static Vector boundary;

    // private static final double scale = 2/3;
    private static final double initSpeed = 3.0;

    final double INIT_SICK_PROB = 0.3;  // 1 alla startar sjuka
    final double GET_WELL_PROB = 0.1;   // 1 alltid frisk
    final double DIE_PROB = 0.1;        // 1 alltid död
    final double INFECT_PROB = 0.9;       // 1 smittar alltid

    Patientball(Vector initialPosition) {
        super(initialPosition);
        super.radius = 10;
        super.diameter = 20;
        super.friction = 0.0;
        super.frictionFormula = 0.0;
        super.velocity = new Vector(initSpeed * 2 * (Math.random() - 0.5), initSpeed * 2 * (Math.random() - 0.5));
    
        isSick = (Math.random() <= INIT_SICK_PROB);
        if(isSick) sickCount++;
        setColor();
    }
    void setColor() {
        super.primaryColor = (isDead) ? Color.black : (isSick) ? Color.red : Color.white;
        // super.auxiliaryColor = (isDead) ? Color.black : (isSick) ? Color.red : Color.white;
    }

    @Override 
    boolean isMoving() {
        return velocity.magnitude() > 0;
    }
    @Override 
    boolean detectEdgeCollision() {
        return Vector.distance(position, origo) + this.radius >= Math.sqrt(boundary.x * boundary.y);
    }
    @Override 
    void edgeCollision() {
        System.out.println("Edge Collision!");
        Vector n = Vector.subtract(position, origo).normalize();   // outward normal
        double vn = Vector.scalar(velocity, n);
        if (vn > 0) velocity.decrease(Vector.multiply(2 * vn, n));  // reflect only if moving outward

        if (isDead || !isSick) {
            return;
        } else if (Math.random() <= DIE_PROB) {
            isDead = true;
            isSick = false;
            sickCount--;
            deadCount++;
        } else if (Math.random() < GET_WELL_PROB){
            isSick = false;
            sickCount--;
        }
        setColor();
    }
    @Override
    void ballCollision(Ball ball){
        super.ballCollision(ball);
        if (!(ball instanceof Patientball)) return;
        Patientball pball = (Patientball) ball;

        if (isDead || !isSick || pball.isDead) {
            return;
        } else if (Math.random() <= DIE_PROB) {
            isDead = true;
            isSick = false;
            sickCount--;
            deadCount++;
        } else if (Math.random() < GET_WELL_PROB){
            isSick = false;
            sickCount--;
        } else {
            pball.contaminate();  
        }
        setColor();
    }
    void contaminate() {
        if(!isDead && !isSick) {
            isSick = (new Random().nextDouble() <= INFECT_PROB);
            if(isSick) sickCount++;
            setColor();
        }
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
