import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

  // Table contains: constants for graphics and instance variables relating to the balls. 
 // Each time the timer is triggered one frame of the simulation is performed and subsequently rendered. 
// The table automatically pauses the global timer in Lab5 after each sequence of simulations has finished.

public class Petridish extends JPanel implements ActionListener {
    private final int radius = 300;
    private final int diameter = 2 * radius;
    
    private final Color bg = Color.black;
    private final int padding = 30;
    private final Color edgeColor = Color.lightGray;
    private final int edgeThickness = 2;
    private final Color dishColor = Color.orange.darker();

    private final int patientQuota = 50;
    private Patientball[] population = new Patientball[patientQuota];
        
    Petridish() {
        setPreferredSize(new Dimension(
            2 * padding + edgeThickness + diameter,
            2 * padding + edgeThickness + diameter)
        );

        Patientball.origo = new Vector(padding + radius, padding + radius);
        Patientball.boundary = new Vector(radius, radius);

        initPatients();
    }
    
    private void initPatients() {
        for (int i = 0; i < patientQuota; i++) {            
            Boolean validPosition = false;
            Vector initialPosition = new Vector(0.0,0.0);
            Patientball newPatient = new Patientball(initialPosition);
            
            while (!validPosition) {
                double rad = Math.PI * Math.random();       // initial position is limited to bottom half
                double len = Math.sqrt(Math.random()) * (this.radius - newPatient.getRadius());
                newPatient.updatePosition(
                    Vector.sum(
                        Patientball.origo,
                        Vector.multiply(
                            // Patientball.bounadry.magnitude() * Math.random() - Patientball.radius,
                            len,
                            new Vector(
                                Math.cos(rad), 
                                Math.sin(rad)
                            )
                        )
                    )
                );

                validPosition = true;
                for (int j = 0; j < i; j++) {
                    if (newPatient.detectBallCollision(population[j])) { 
                        validPosition = false; 
                        break; 
                    }
                }
            }
            population[i] = newPatient;
            System.out.println("Spawning patient " + Patientball.ballCount + 
                               " at Pos: " + newPatient.position.x + "; " + newPatient.position.y);
        }
    }

    public void actionPerformed(ActionEvent e) {          // Linked with Timer event
        for (Patientball patient : population) {
            patient.move(population);
        }
        repaint();

        checkSimState();
    }
    private void checkSimState() {
        System.out.println("Sick: " + Patientball.sickCount + ", Dead: " + Patientball.deadCount);
        if (Patientball.sickCount == 0 || Patientball.sickCount == Patientball.ballCount) { Lab5.pause(Lab5.diseaseTimer);} 
    }

    public void paintComponent(Graphics graphics) {
        setBackground(bg);

        super.paintComponent(graphics);
        Graphics2D g2D = (Graphics2D) graphics;

        g2D.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING, 
            RenderingHints.VALUE_ANTIALIAS_ON
        ); // smoother graphics

        // draw dish
        g2D.setColor(dishColor);
        g2D.fillOval(
            padding, 
            padding, 
            diameter, 
            diameter
        );
        // draw edge
        g2D.setColor(edgeColor);
        g2D.setStroke(new BasicStroke(edgeThickness));
        g2D.drawOval(
            padding - edgeThickness / 2, 
            padding - edgeThickness / 2, 
            diameter + edgeThickness, 
            diameter + edgeThickness
        );
        // draw patients
        for (Patientball patient : population) {
            patient.paint(g2D);
        }
    }
}