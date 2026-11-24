import java.awt.*;

  // Ball //
 // The ball has instance variables relating to its graphics and game state:
// position, velocity, and the position from which a shot is aimed (if any).

public class Ball {
    private final double RADIUS = 15;
    private final double DIAMETER = 2 * RADIUS;

    private Color color;
    private final int rimSize = 2;
    private final Color rimColor = Color.black;

    private final double frametime = 1000 / Lab5.fps;
    private final double FRICTION = 0.015;
    private final double FRICTION_PER_UPDATE = 1.0 - Math.pow(1.0 - FRICTION, frametime);
      // ^ its friction constant (normed for 100 updates/second) 
     // friction is applied each simulation step 
    // don't ask - I no longer remember how I got to this
                                                    
    private Vector position;
    private Vector velocity;
    private Vector aimPosition;              // if aiming for a shot, ow null

    Ball(Vector initialPosition) {
        position = initialPosition;
        velocity = Vector.ZERO;  
        color = Color.white;
    }

    private boolean isAiming() {
        return aimPosition != null;
    }
    
    boolean isMoving() {    // if moving too slow I am deemed to have stopped
        return velocity.magnitude() > FRICTION_PER_UPDATE;
    }
    void move() {
         if (isMoving()) {                                   
            position.increase(velocity);      
            velocity.decrease(Vector.mult(FRICTION_PER_UPDATE, velocity.norm()));
        }                                          
    }
    
    void setAimPosition(Vector grabPosition) {
        if (Vector.distance(position, grabPosition) <= RADIUS) {
            aimPosition = grabPosition;
        }
    }
    
    void updateAimPosition(Vector newPosition) {
        if (isAiming()){
            aimPosition = newPosition;
        }
    }

    void shoot() {
        if (isAiming()) {
            Vector aimingVector = Vector.sub(position, aimPosition);
            velocity = Vector.mult(
                Math.sqrt(10.0 * aimingVector.magnitude() / Lab5.fps),
                aimingVector.norm()
            );  // don't ask - determined by experimentation
            aimPosition = null;
        }
    }
    
      // paint: to draw the ball, first draw a black ball
     // and then a smaller ball of proper color inside
    // this gives a nice thick border
    void paint(Graphics2D g2D) {
        g2D.setColor(rimColor);
        g2D.fillOval(
            (int) (position.x - RADIUS + 0.5),
            (int) (position.y - RADIUS + 0.5),
            (int) DIAMETER,
            (int) DIAMETER
        );
        g2D.setColor(color);
        g2D.fillOval(
            (int) (position.x - RADIUS + 0.5 + rimSize),
            (int) (position.y - RADIUS + 0.5 + rimSize),
            (int) (DIAMETER - 2 * rimSize),
            (int) (DIAMETER - 2 * rimSize)
        );
        if (isAiming()) {
            paintAimingLine(g2D);
        }
    }
    
    private void paintAimingLine(Graphics2D graph2D) {
            Vector.paintLine(
                graph2D,
                aimPosition, 
                Vector.sub(Vector.mult(2, position), aimPosition)
            );
    } 
}
