import java.awt.event.*;

 // This class is a 2D vector; a pair (x,y) of doubles.
// Also includes various utility methods to compute with vectors.

public class Vector {
    double x, y;
    static final Vector ZERO = new Vector(0, 0);

    Vector(double xValue, double yValue) {
        x = xValue;
        y = yValue;
    }
    
    // Create a Vector from a mouse event
    Vector(MouseEvent event) {
        x = event.getX();
        y = event.getY();
    }
    
    void increase(Vector v) {           
        x += v.x;
        y += v.y;
    }
    void decrease(Vector v) {
        x -= v.x;
        y -= v.y;
    }
    
    double magnitude() {                        
        return Math.sqrt(x * x + y * y);
    }
    Vector normalize() {
        return new Vector(x / magnitude(), y / magnitude());
    }
    
    static Vector sum(Vector a, Vector b) {
        return new Vector(a.x + b.x, a.y + b.y);
    }
    static Vector subtract(Vector a, Vector b) {        
        return new Vector(a.x - b.x, a.y - b.y);
    }
    static Vector multiply(double c, Vector v) {
        return new Vector(c * v.x, c * v.y);
    }

    static double distance(Vector a, Vector b) {
        return Vector.subtract(a, b).magnitude();
    }
    static double scalar(Vector a, Vector b) {
        return a.x * b.x + a.y * b.y;
    } 
}