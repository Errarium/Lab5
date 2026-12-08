package L5;
import java.awt.*;
import java.awt.event.*;

public class Cueball extends Ball implements MouseListener, MouseMotionListener {
    private Vector aimPosition;
    private Color aimColor = Color.lightGray.brighter();


    Cueball(Vector initialPosition) {
        super(initialPosition, 0);
    }

    @Override 
    void setColor() {
        super.primaryColor = Color.white;
    }

    private boolean isAiming() {
        return !isMoving() && aimPosition != null;
    }

    void setAimPosition(Vector grabPosition) {
        if (Vector.distance(position, grabPosition) <= radius) {
            aimPosition = grabPosition;
        }
    }

    void updateAimPosition(Vector newPosition) {
        if (isAiming()) {
            aimPosition = newPosition;
        }
    }

    void shoot() {
        if (isAiming()) {
            Vector aimingVector = Vector.subtract(position, aimPosition);
            velocity = Vector.multiply(
                    Math.sqrt(10.0 * aimingVector.magnitude() / Lab5.fps),
                    aimingVector.normalize());
            aimPosition = null;
            Table.gm.checkGameState();
        }
    }

    void placeBall(Vector grabPosition) {
        if (!hasFallen()){
            return;
        }
        if (!validPosition(grabPosition,this)){
            return;
        }
        updatePosition (grabPosition);

        resetFall(); 

        if (!Table.getBalls().contains(this)){
            Table.getBalls().add(this);
        }
        System.out.println("Placing cueball with index: " + getIndex());
    }

    boolean validPosition (Vector vector, Ball ball) {
        if (tablePosition (vector) && holePosition (vector) && otherBallsPosition (vector, ball)){
            return true;
        }
        return false;
    }
    
    
    boolean tablePosition (Vector vector){
        return (vector.x - radius > Ball.upperBoundary.x
            && vector.y - radius > Ball.upperBoundary.y
            && vector.x + radius < Ball.lowerBoundary.x
            && vector.y + radius < Ball.lowerBoundary.y);
    }

    boolean holePosition (Vector vector){
        for (Vector hole : Table.getHoles()) {
                if (Vector.distance(vector, hole) < (Table.getHoleRadius() + radius)) {
                    return false;
                }
        }
        return true;
    }

    boolean otherBallsPosition (Vector vector, Ball ball){
        for (Ball otherBall : Table.getBalls()) {
                if (ball != otherBall && Vector.distance(vector, otherBall.position) <= diameter){
                    return false; 
                }
        }
        return true;
    }

    public void mousePressed(MouseEvent event) {
        Vector mousePosition = new Vector(event);
        this.setAimPosition(mousePosition);
        this.placeBall(mousePosition);
        // Lab5.resume(); // To show aiming line
    }

    public void mouseDragged(MouseEvent event) {
        Vector mousePosition = new Vector(event);
        this.updateAimPosition(mousePosition);
        Lab5.resume(Lab5.ballTimer); // To show aiming line
    }

    public void mouseReleased(MouseEvent e) {
        this.shoot();
        Lab5.resume(Lab5.ballTimer);
    }

    // Obligatory empty listener methods
    public void mouseClicked(MouseEvent e) {
    }

    public void mouseEntered(MouseEvent e) {
    }

    public void mouseExited(MouseEvent e) {
    }

    public void mouseMoved(MouseEvent e) {
    }

    @Override
    void paint(Graphics2D g2D) {
        // first paint the rim
        g2D.setColor(rimColor);
        g2D.fillOval(
            (int) (position.x - radius + 0.5),
            (int) (position.y - radius + 0.5),
            (int) diameter,
            (int) diameter
        );
        // then a the solid ball
        g2D.setColor(primaryColor);
        g2D.fillOval(
            (int) (position.x - radius + 0.5 + rimSize),
            (int) (position.y - radius + 0.5 + rimSize),
            (int) (diameter - 2 * rimSize),
            (int) (diameter - 2 * rimSize)
        );

        if (isAiming()) {
            g2D.setColor(aimColor);
            g2D.drawLine(
                (int) aimPosition.x,
                (int) aimPosition.y,
                (int) Vector.subtract(Vector.multiply(2, position), aimPosition).x,
                (int) Vector.subtract(Vector.multiply(2, position), aimPosition).y
            );
        }
    }
}