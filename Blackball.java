import java.awt.*;

public class Blackball extends Ball{
    Blackball(Vector initialPosition) {
        super(initialPosition);
        super.ballIndex = 1;
    }
    
    void setColor() {
        super.primaryColor = Color.black;
        super.auxiliaryColor = Color.black;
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