//bullet class used to interact with the game
import java.awt.*;
public class Bullet {

    private int x;
    private int y;
    private int dy;
    private Color color;

    //color changes every bullet fired, with mixed rarity of bullets
    public Bullet(int x, int y, int dy){
        this.x = x;
        this.y = y;
        this.dy = dy;
        double roll = Math.random();
        if(roll < 0.40)       color = Color.YELLOW;
        else if(roll < 0.60)  color = Color.GREEN;
        else if(roll < 0.80)  color = Color.CYAN;   // see note below
        else if(roll < 0.98)  color = Color.BLUE;
        else                  color = Color.WHITE;
    }

    //getters and helpers
    public void update(){
        y += dy;
    }
    public boolean isOffScreen() {
        return y < 0 || y > 800;
    }

    //hitbox
    public Rectangle getBounds(){
        return new Rectangle(x-2,y,4,12);
    }
    public void draw(Graphics g){
        g.setColor(color);
        g.fillRect(x-1, y, 2, 12);

    }

}
