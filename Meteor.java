//meteor class that creates an object that, when hit with a bullet will explode and kill all enemies on the field
import java.awt.*;

public class Meteor {

    int x, y;
    int speed = 3;
    int size = 30;

    public Meteor(int x, int y) {
        this.x = x;
        this.y = y;
    }

    //movement
    public void update() {
        y += speed;
    }

    public void draw(Graphics g) {

        // glow (soft outer circle)
        g.setColor(new Color(255, 200, 150, 40));
        g.fillOval(x - size, y - size, size * 2, size * 2);

        // main body
        g.setColor(new Color(120, 120, 120));
        g.fillOval(x - size/2, y - size/2, size, size);

        g.setColor(new Color(100, 100, 100));
        g.fillOval(x - size/2 + 3, y - size/2 + 2, size - 4, size - 4);

        // shadow
        g.setColor(new Color(70, 70, 70));
        g.fillOval(x - size/4, y, size/2, size/2);

        // highlight
        g.setColor(new Color(200, 200, 200));
        g.fillOval(x - size/5, y - size/3, size/6, size/6);

        // small craters
        g.setColor(new Color(60, 60, 60));
        g.fillOval(x - 5, y + 2, 5, 5);
        g.fillOval(x + 3, y - 4, 4, 4);
    }

    //hitbox
    public Rectangle getBounds() {
        return new Rectangle(x - size/2, y - size/2, size, size);
    }

    //getters and helpers
    public boolean isOffScreen() {
        return y > 800;
    }

    public int getX() {
        return x;
    }
    public int getY() {
        return y;
    }
}