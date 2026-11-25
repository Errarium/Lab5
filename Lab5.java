import javax.swing.*;

// Lab5 handles timings for the simulation
public class Lab5 {
    final static double fps = 60.0;    // Global constant: target fps
    final static double frametime = 1000.0 / fps;
    static Timer simulationTimer = null;
    public static void main(String[] args) {
        JFrame frame = new JFrame("Biljard.java");          
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Table table = new Table();     
        simulationTimer = new Timer((int) (frametime), table);      

        frame.add(table);  
        frame.pack();
        frame.setVisible(true);
    }
    public static void pause(){
        if (simulationTimer.isRunning()) {
            simulationTimer.stop();  
            System.out.println("Simulation paused");    
        }
    }
    public static void resume(){
        if (!simulationTimer.isRunning()) {
            simulationTimer.start();   
            System.out.println("Simulation resumed");
        }
    }
}