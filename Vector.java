import java.awt.*;
import java.awt.event.*;

  // Vector //
 // This class is a 2D vector; a pair (x,y) of doubles.
// Also includes various utility methods to compute with vectors.

public class Vector {
    double x, y;
    static final Vector ZERO = new Vector(0, 0);

    Vector(double xVal, double yVal) {
        x = xVal;
        y = yVal;
    }
    
    // Create a Vector from a mouse event
    Vector(MouseEvent event) {
        x = event.getX();
        y = event.getY();
    }
    
    void increase(Vector c) {           
        x += c.x;
        y += c.y;
    }
    void decrease(Vector c) {
        x -= c.x;
        y -= c.y;
    }
    double magnitude() {                        
        return Math.sqrt(x * x + y * y);
    }
    // norm: a normalized vector at the same direction
    Vector norm() {
        return new Vector(x / magnitude(), y / magnitude());
    }

    static Vector sub(Vector a, Vector b) {        
        return new Vector(a.x - b.x, a.y - b.y);
    }
    static Vector mult(double c, Vector v) {
        return new Vector(c * v.x, c * v.y);
    }

    static double distance(Vector a, Vector b) {
        return Vector.sub(a, b).magnitude();
    }
    
    // scalar product
    static double scal(Vector a, Vector b) {
        return a.x * b.x + a.y * b.y;
    } 

    // paint line between points
    static void paintLine(Graphics2D graph2D, Vector a, Vector b){
        graph2D.setColor(Color.black);
        graph2D.drawLine((int)a.x, (int)a.y, (int)b.x, (int)b.y);
    }
}