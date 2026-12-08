import javax.swing.*;

// Lab5 handles timings for the simulation
public class Lab5 {
    final static double fps = 60.0; // Global constant: target fps
    final static double frametime = 1000.0 / fps;

    public static Timer ballTimer = null;

    public static Timer diseaseTimer = null;

    public static void main(String[] args) {
        String mode = (args.length > 0) ? args[0] : "epidemic";      // default mode
        if (mode.equals("epidemic") || mode.equals("both")) initEpidemic();
        if (mode.equals("biljard")  || mode.equals("both")) initBilijard();
    }

    public static void pause(Timer simulationTimer) {
        if (simulationTimer.isRunning()) {
            simulationTimer.stop();
            // System.out.println("Simulation paused");
        }
    }

    public static void resume(Timer simulationTimer) {
        if (!simulationTimer.isRunning()) {
            simulationTimer.start();
            // System.out.println("Simulation resumed");
        }
    }

    private static void initBilijard() {
        JFrame frame = new JFrame("Biljard.java");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Table table = new Table();
        ballTimer = new Timer((int) (frametime), table);

        frame.add(table);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void initEpidemic() {
        JFrame frame = new JFrame("Epidemic.java");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Petridish petridish = new Petridish();
        diseaseTimer = new Timer((int) (frametime), petridish);

        frame.add(petridish);
        frame.pack();
        frame.setVisible(true);

        diseaseTimer.start();
    }
}