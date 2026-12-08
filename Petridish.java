import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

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

    private final int patientQuota = 67;
    private ArrayList<Ball> population = new ArrayList<Ball>();
        
    Petridish() {
        setPreferredSize(new Dimension(
            2 * padding + edgeThickness + diameter,
            2 * padding + edgeThickness + diameter)
        );

        Patientball.origo = new Vector(padding + radius, padding + radius);
        Patientball.boundary = new Vector(radius, radius);

        initPatients();

        System.out.println( "Healthy: " + (patientQuota - Patientball.sickCount) + ", Sick: " + Patientball.sickCount);
    }
    
    private void initPatients() {
        for (int i = 0; i < patientQuota; i++) {            
            Boolean validPosition = false;
            Vector initialPosition = new Vector(0.0,0.0);
            Patientball newPatient = new Patientball(initialPosition, i);
            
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
                for (Ball patient : population) {
                    if (newPatient.detectBallCollision(patient)) { 
                        validPosition = false; 
                        break; 
                    }
                }
            }

            population.add(newPatient);
            System.out.println("Spawning patient " + newPatient.getIndex() + " at Pos: " + newPatient.position.x + "; " + newPatient.position.y);
        }
    }

    public void actionPerformed(ActionEvent e) {          // Linked with Timer event
        for (int index = 0; index < population.size(); index++) {
            Patientball patient = (Patientball) population.get(index);
            if (patient.inCoffin()) {
                population.remove(index);
                System.out.println("Patient " + patient.getIndex() + " was buried!");
                index--;
            } else {
                patient.move(population);
            }
        }
        repaint();

        checkSimState();
    }
    private void checkSimState() {
        if (Patientball.sickCount == 0) { 
            Lab5.pause(Lab5.diseaseTimer);
            System.out.println( "Healthy: " + (patientQuota - (Patientball.sickCount + Patientball.deathCount) ) + 
                                ", Sick: " + Patientball.sickCount + ", Dead: " + Patientball.deathCount);
        } 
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
        for (Ball patient : population) {
            patient.paint(g2D);
        }
    }
}