import javax.swing.*;
import java.awt.*;

public class Main {

    public static void main(String[] args){
        //constructs frame where game will take place
        JFrame frame = new JFrame("Space Invaders");
        frame.setMinimumSize(new Dimension(600, 800));
        frame.setBackground(Color.BLACK);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        //adds the customPanel where the game mechanics will take place
        GamePanel panel = new GamePanel();
        panel.setBackground(Color.BLACK);
        frame.add(panel);

        frame.setVisible(true);

        //enables keyListener
        panel.requestFocusInWindow();
    }

}
