import java.awt.*;
import java.awt.event.*;

public class Cueball extends Ball implements MouseListener, MouseMotionListener {
    private Vector aimPosition;
    private Color aimColor = Color.lightGray.brighter();

    Cueball(Vector initialPosition) {
        super(initialPosition);
    }
    void setColor(){
        super.primaryColor = Color.white;
        super.auxiliaryColor = Color.white;
    }

    private boolean isAiming() {
        return aimPosition != null;
    }
    void setAimPosition(Vector grabPosition) {
        if (!isMoving() && Vector.distance(position, grabPosition) <= radius) {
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
            Vector aimingVector = Vector.subtract(position, aimPosition);
            velocity = Vector.multiply(
                Math.sqrt(10.0 * aimingVector.magnitude() / Lab5.fps),
                aimingVector.normalize()
            );
            aimPosition = null;
        }
    }

    public void mousePressed(MouseEvent event) {
        Vector mousePosition = new Vector(event);
        this.setAimPosition(mousePosition);
        // Lab5.resume();      //  To show aiming line
    }
    public void mouseDragged(MouseEvent event) {
        Vector mousePosition = new Vector(event);
        this.updateAimPosition(mousePosition);
        Lab5.resume();      //  To show aiming line
    }
    public void mouseReleased(MouseEvent e) {
        this.shoot();
        Lab5.resume();
    }

    // Obligatory empty listener methods
    public void mouseClicked(MouseEvent e) {}
    public void mouseEntered(MouseEvent e) {}
    public void mouseExited(MouseEvent e) {}
    public void mouseMoved(MouseEvent e) {}

   
    void paint(Graphics2D g2D) {
        super.paint(g2D);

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