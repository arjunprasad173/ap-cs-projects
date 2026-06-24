//enemy class which can enable diverse movement, draw the sprite, and fire bullets randomly
import java.awt.*;
public class Enemy {
    private int x;
    private int y;
    private int hp;
    private boolean alive;
    private double speed;
    private int shootCooldown = 100;
    private int moveDist = 2;          // horizontal speed
    private int moveTimer = 0;   // for direction changes

    public Enemy(int x, int y){
        this.x = x;
        this.y = y;
        hp = 1;
        alive = true;
        speed = 1;
    }

    //enables movement
    public void move() {

        x += moveDist;

        // bounce off walls
        if (x < 20 || x > 580) {
            moveDist *= -1;
            y += 20;
        }

        y += 0.3;

        moveTimer++;
        if (moveTimer > 120) {
            moveDist *= -1;
            moveTimer = 0;
        }
    }

    public void draw(Graphics g){

        g.setColor(Color.WHITE);
        g.fillOval(x-20, y-20, 40, 40);

        g.setColor(new Color(115, 0, 115));
        g.fillOval(x-18, y-18, 36, 36);

        g.setColor(Color.GREEN);
        g.fillOval(x-12, y-12, 24, 24);

        g.setColor(Color.WHITE);
        g.fillOval(x-7, y-7,14,14);

        g.setColor(Color.BLACK);
        g.fillOval(x-4, y-4, 8,8);


    }

    //getter for hitbox
    public Rectangle getBounds() {
        return new Rectangle(x - 20, y - 20, 40,40);
    }

    //getter and helpers

    public boolean isAlive() {
        return alive;
    }

    public void move(int dist){
        x+=dist;
    }

    public int getX() {
        return x;
    }

    public void setShootCooldown(int s){
        shootCooldown = s;
    }

    public void setSpeed(double x){
        speed = x;
    }
    public int getY() {
        return y;
    }

    public void kill(){
        alive = false;
    }

    //enemy bullet shooting logic
    public Bullet tryShoot(int playerX) {
        shootCooldown--;
        // only shoot if roughly lined up with player
        boolean aligned = Math.abs(playerX - x) < 25;
        if (shootCooldown <= 0 && aligned) {
            if (Math.random() < 0.3) { // higher chance, but only when aligned
                shootCooldown = 60;
                return new Bullet(x, y + 20, 6); // straight down
            }
        }
        return null;
    }
}
