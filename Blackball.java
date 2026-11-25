import java.awt.*;

public class Blackball extends Ball{
    Blackball(Vector initialPosition) {
        super(initialPosition);
    }
    
    @Override 
    void setColor(){
        super.primaryColor = Color.black;
        super.auxiliaryColor = Color.black;
    }
}