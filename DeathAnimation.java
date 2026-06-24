//class which creates a small animation whenever a player or enemy dies
import java.awt.*;

public class DeathAnimation {

    private int x;
    private int y;
    private int frame;
    private boolean isComplete;
    private String type;

    public DeathAnimation(int x, int y, String t){
        this.x = x;
        this.y = y;
        frame = 0;
        isComplete = false;
        type = t;
    }

    public void update(){
        frame++;
        if(frame > 15){
            isComplete = true;
        }
    }

    public boolean isComplete() {
        return isComplete;
    }

    //different animation depending on who is hit, white expanding circle or red circle
    public void draw(Graphics g){
        if(type.equals("enemy")) {
            g.setColor(Color.WHITE);
            g.drawOval(x - frame, y - frame, frame, frame);
        } else if (type.equals("playerHit")) {

            int size = (20 - frame) * 3;

            g.setColor(Color.RED);
            g.fillOval(x - size / 2, y - size / 2, size, size);
        }

    }

}
