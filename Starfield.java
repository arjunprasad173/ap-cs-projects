//starfield class which creates the space background
import java.awt.*;
import java.util.Random;

public class Starfield {
    private static class Star{
        int x;
        double y;
        int size;
        double speed;
        int brightness;
    }
    private final Star[] stars;
    private final int width;
    private final int height;

    public Starfield(int width, int height, int count){
        this.width = width;
        this.height = height;
        this.stars = new Star[count];

        for (int i = 0; i < count; i++) {
            stars[i] = makeStar((int)(Math.random() * height));
        }
    }

    //spawns stars randomly with varying brightness, size, and speed
    private Star makeStar(int yPos){
        Star s = new Star();
        s.x = (int)(Math.random() * width);
        s.y = yPos;

        double roll = Math.random();
        if (roll < 0.70) {
            s.size = 1;
            s.speed = 0.3;
            s.brightness = 100 + (int)(Math.random() * 80);  // dim
        } else if (roll < 0.95) {
            s.size = 2;
            s.speed = 0.7;
            s.brightness = 160 + (int)(Math.random() * 60);
        } else {
            s.size = 3;
            s.speed = 1.2;
            s.brightness = 220 + (int)(Math.random() * 35);  // bright
        }
        return s;
        }

        //spawn new stars when they go offscreen
    public void update() {
        for (Star s : stars) {
            s.y += s.speed;
            if (s.y > height) {
                Star fresh = makeStar(0);
                s.x = fresh.x;
                s.y = 0;
                s.size = fresh.size;
                s.speed = fresh.speed;
                s.brightness = fresh.brightness;
            }
        }
    }

    //star sprite
    public void draw(Graphics g) {
        for (Star s : stars) {
            g.setColor(new Color(s.brightness, s.brightness, s.brightness));
            g.fillRect(s.x, (int) s.y, s.size, s.size);
        }
    }
}


