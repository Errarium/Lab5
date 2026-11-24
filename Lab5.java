import javax.swing.*;

public class Lab5 {
    final static double fps = 60;    // Global constant: target fps
    public static void main(String[] args) {
        JFrame frame = new JFrame("Biljard.java");          
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Table table = new Table();           

        frame.add(table);  
        frame.pack();
        frame.setVisible(true);
    }
}