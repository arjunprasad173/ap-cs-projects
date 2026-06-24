//Player class which can create a sprite, enable movement and hitbox
import java.awt.*;

public class Player {

    private int x;
    private int y;
    private int hp;

    public Player(int x, int y){
        this.x = x;
        this.y = y;
        this.hp = 100;
    }

    public void draw(Graphics g){
        g.setColor(Color.RED);

// left wing
        int[] leftX = {x -10, x - 25, x-10};
        int[] leftY = {y-5, y+30, y+30};
        g.fillPolygon(leftX, leftY, 3);

// right wing
        int[] rightX = {x +10, x + 25, x +10};
        int[] rightY = {y-5, y+30, y+30};
        g.fillPolygon(rightX, rightY, 3);

// body
        g.setColor(Color.WHITE);
        g.fillOval(x - 15, y - 30, 30, 60);


// cockpit (top triangle)
        g.setColor(Color.RED);
        int[] topX = {x, x + 12, x - 12};
        int[] topY = {y - 40, y - 20, y - 20};
        g.fillPolygon(topX, topY, 3);

// window
        g.setColor(Color.CYAN);
        g.fillOval(x - 5, y - 10, 10, 10);
    }

//movement enablers
    public void moveLeft() {
        if(x - 20 > 0) {
            x -= 5;
        }
    }

    public void moveRight() {
        if(x + 20 < 600) {
            x += 5;
        }
    }

    //getters and helpers
    public int getY() {
        return y;
    }

    public int getX() {
        return x;
    }

    public Rectangle getBounds() {
        return new Rectangle(x - 20, y - 20, 40,40);
    }
}
