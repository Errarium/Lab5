import java.awt.*;

public class Blackball extends Ball{
    Blackball(Vector initialPosition) {
        super(initialPosition, 8);
    }
    
    @Override 
    void setColor() {
        super.primaryColor = Color.black;
        super.auxiliaryColor = Color.black;
    }
    @Override
    public void setIndex(int i) {
        assert i == 8 : "Index of blackball is always 8!";
        super.setIndex(i);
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
        // then the solid ball
        g2D.setColor(primaryColor);
        g2D.fillOval(
            (int) (position.x - radius + 0.5 + rimSize),
            (int) (position.y - radius + 0.5 + rimSize),
            (int) (diameter - 2 * rimSize),
            (int) (diameter - 2 * rimSize)
        );
    }
}