//GamePanel class starts the game loop, updates the game, allows the drawing of custom sprites, and is the
// "board" which the game is played on

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;

public class GamePanel extends JPanel implements KeyListener {

    //checks if the arrow keys are being pressed at the moment, enables player movement
    public static boolean leftPressed = false;
    public static boolean rightPressed = false;
    public static Player player;

    //holds all enemies present on the field
    public static ArrayList<Enemy> enemies = new ArrayList<Enemy>();
    public static ArrayList<Bullet> bullets = new ArrayList<Bullet>();
    public static ArrayList<Bullet> enemyBullets = new ArrayList<Bullet>();
    public static int score;
    public static ArrayList<DeathAnimation> animations = new ArrayList<>();
    public static int wave = 1;

    //tracker of the status of the game, depending on this key inputs will have different results
    public static String gameState = "menu";
    public static int highScore  = 0;

    //holds each player's score
    public static ArrayList<Score> ScoreList = new ArrayList<>();
    public static int lives = 3;

    //holds name of the current player of the game and the names of all the players to play the game
    public static String activePlayer = "";
    public static String currentName = "";
    public static ArrayList<String> players = new ArrayList<>();


    public static Starfield starfield = new Starfield(600, 800, 80);

    //variables to indicate when an event is happening and for how long
    public static boolean ignoreNextTyped = false;
    public static boolean showNameWarning = false;
    public static int warningTimer = 0;
    public static int invincibilityTimer = 90;

    //holds all meteors currently present on the field
    public static ArrayList<Meteor> meteors = new ArrayList<>();
    //enables meteor functionality
    public static boolean shockwaveActive = false;
    public static int shockwaveRadius = 0;
    public static int shockwaveX;
    public static int shockwaveY;

    //timers for game events
    public static int waveDelay = 0;
    public static boolean between = false;



    Timer timer;

    public GamePanel() {
        //enables key inputs
        setFocusable(true);
        addKeyListener(this);

        //adds player
        player = new Player(250, 700);

        //game loop
        timer = new Timer(16, e -> {
                starfield.update();
                //only "starts" the game when the player can actually start playing
                if (gameState.equals("playing")) {
                    updateGame();
                }
                repaint();

        });
            timer.start();

    }

    public void updateGame(){
        //enables player movement
        if(leftPressed){
            player.moveLeft();
        }
        if(rightPressed){
            player.moveRight();
        }

        //spawns in meteors if past wave 3
        if (Math.random() < 0.0005 && meteors.size() < 1 && wave > 3 && !between){
            int x = (int)(Math.random() * getWidth());
            meteors.add(new Meteor(x, 0));
        }

        //updates meteor position and removes them if offscreen
        for (int i = 0; i < meteors.size(); i++) {
            Meteor m = meteors.get(i);
            m.update();

            if (m.isOffScreen()) {
                meteors.remove(i);
                i--;
            }
        }

        if (invincibilityTimer > 0) {
            invincibilityTimer--;
        }

        //if an enemy reaches the bottom of the screen the game is over
        for (int i = 0; i < enemies.size(); i++) {
            enemies.get(i).move();
            if(enemies.get(i).getY() > 800){
                gameState = "gameOver";
            }
        }

        //bullet update
        for (int i = 0; i < bullets.size(); i++) {
            Bullet b = bullets.get(i);
            b.update();

            if (b.isOffScreen()) {
                bullets.remove(i);
                i--;
            }
        }

        //enemy bullet update
        for (int i = 0; i < enemies.size(); i++) {
            Enemy e = enemies.get(i);

            Bullet b = e.tryShoot(player.getX());
            if (b != null) {
                enemyBullets.add(b);
            }


        }

        //collision logic, if hitbox of enemy bullet hits player hitbox, remove a life, enable invicibility timer, or end the game
        for (int i = 0; i < enemyBullets.size(); i++) {
            Bullet b = enemyBullets.get(i);
            b.update();
            if (b.getBounds().intersects(player.getBounds()) && invincibilityTimer == 0) {
                animations.add(new DeathAnimation(player.getX(), player.getY(), "playerHit"));
                lives--;
                invincibilityTimer = 60; // 1 second of shield
                if (lives == 0) {
                    gameState = "gameOver";
                    //if the game ends, add the current score to the leaderboard
                    int finalWave = wave;
                    ScoreList.add(new Score(activePlayer, score, finalWave));
                    sortScoresDescending(ScoreList);

                    if (ScoreList.size() > 10) {
                        ScoreList.remove(ScoreList.size() - 1);
                    }
                }
                enemyBullets.remove(i);
                i--;
                continue;
            }
            if (b.isOffScreen()) {
                enemyBullets.remove(i);
                i--;
            }
        }

        //collsion logic for player bullets with enemies
        for(int i = 0; i< bullets.size(); i++){
            Bullet b = bullets.get(i);

            for(int j = 0; j < enemies.size(); j++){
                Enemy e = enemies.get(j);

                //collision logic for player bullets with meteors
                for (int x = 0; x < meteors.size(); x++) {
                    Meteor m = meteors.get(x);
                    if (b.getBounds().intersects(m.getBounds())) {
                        shockwaveActive = true;
                        shockwaveRadius = 0;
                        shockwaveX = m.getX();
                        shockwaveY = m.getY();
                        meteors.remove(x);
                        bullets.remove(i);
                        i--;
                        break;
                    }
                }

                //adds new death animation when the enemies die as well as increases the score
                if(b.getBounds().intersects(e.getBounds())){
                    animations.add(new DeathAnimation(enemies.get(j).getX(), enemies.get(j).getY(), "enemy"));
                    enemies.remove(j);
                    bullets.remove(i);
                    score+=200;
                    if(score > highScore){
                        highScore = score;
                    }
                    i--;
                    j--;
                    break;
                }

            }

        }

        //updates meteor enemy-killing logic
        if (shockwaveActive) {
            shockwaveRadius += 15;

            for (int i = 0; i < enemies.size(); i++) {
                Enemy e = enemies.get(i);

                //logic for shockwave that kills enemies
                double dist = Math.hypot(e.getX() - shockwaveX, e.getY() - shockwaveY);

                //adds animations when shockwave hits an enemy
                if (dist < shockwaveRadius) {
                    animations.add(new DeathAnimation(e.getX(), e.getY(), "enemy"));
                    enemies.remove(i);
                    i--;
                    score += 200;
                }
            }

            //when shockwave fills screen, end the animation
            if (shockwaveRadius > 800) {
                shockwaveActive = false;
            }
        }

        //if the user starts the game without entering a name it will block them and ask them to enter a name
        if (showNameWarning) {
            warningTimer--;
            if (warningTimer <= 0) {
                showNameWarning = false;
            }
        }

        //spawn new wave when all enemies dead and in between wave delay is gone
        if (enemies.size() == 0 && !between && !shockwaveActive) {
            between = true;
            waveDelay = 90;
        }

        if (between) {
            waveDelay--;
            if (waveDelay <= 0) {
                spawnWave();
                wave++;
                between = false;
            }
        }


        //death nimations for enemies and players update
        for (int i = 0; i < animations.size(); i++) {
            DeathAnimation d = animations.get(i);
            d.update();

            if (d.isComplete()) {
                animations.remove(i);
                i--;
            }
        }
    }

    //instructions for the player at every state of the game
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (gameState.equals("menu")){
            starfield.draw(g);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 40));
            g.drawString("SPACE INVADERS", 130, 250);

            g.setFont(new Font("Arial", Font.PLAIN, 20));
            g.drawString("Press N for New Player", 170, 350);
            g.drawString("Press SPACE to continue game", 150, 400);

            if (showNameWarning) {
                g.setColor(Color.RED);
                g.setFont(new Font("Arial", Font.BOLD, 20));
                g.drawString("Please enter a name before playing", 140, 480);
            }
            return;
        }

        if (gameState.equals("nameInput")) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 30));
            g.drawString("ENTER NAME", 180, 250);

            g.setFont(new Font("Arial", Font.PLAIN, 25));
            g.drawString(currentName + "_", 200, 320);

            g.setFont(new Font("Arial", Font.PLAIN, 18));
            g.drawString("Press ENTER to confirm", 180, 400);
            g.drawString("ESC to go back", 210, 450);
            g.drawString("Press right and left arrow keys to move", 130, 700);
            g.drawString("Press space to shoot", 200, 650);
            g.drawString("Avoid the enemy bullets and try to hit the meteors!", 110, 600);
            return;
        }

        if(gameState.equals("playing")) {
            //draws each element of the game when the game is actually running
            if (invincibilityTimer == 0 || invincibilityTimer % 10 < 5) {
                player.draw(g);
            }
            for (Meteor m : meteors) {
                m.draw(g);
            }
            if (shockwaveActive) {
                g.setColor(new Color(255, 255, 255, 120));
                g.drawOval(
                        shockwaveX - shockwaveRadius,
                        shockwaveY - shockwaveRadius,
                        shockwaveRadius * 2,
                        shockwaveRadius * 2
                );
            }
            if (invincibilityTimer > 0) {
                g.setColor(new Color(0, 200, 255, 120)); // light blue, transparent
                g.drawOval(player.getX() - 50, player.getY() - 50, 100, 100);
            }
            starfield.draw(g);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Times New Roman", Font.BOLD, 20));
            g.drawString("Score: " + score, 450, 35);
            g.drawString("High score: " + highScore, 10, 35);

            for (Enemy e : enemies) {
                e.draw(g);
            }
            for (Bullet b : bullets) {
                b.draw(g);
            }

            for (Bullet b : enemyBullets) {
                b.draw(g);
            }

            for (DeathAnimation d : animations) {
                d.draw(g);
            }

            //player sprite for lives
            for (int i = 0; i < lives; i++) {
                int lifeX = 30 + i * 40;
                int lifeY = 750;

                g.setColor(Color.RED);

                // left wing
                int[] leftX = {lifeX - 5, lifeX - 12, lifeX - 5};
                int[] leftY = {lifeY, lifeY + 10, lifeY + 10};
                g.fillPolygon(leftX, leftY, 3);

                // right wing
                int[] rightX = {lifeX + 5, lifeX + 12, lifeX + 5};
                int[] rightY = {lifeY, lifeY + 10, lifeY + 10};
                g.fillPolygon(rightX, rightY, 3);

                // body
                g.setColor(Color.WHITE);
                g.fillOval(lifeX - 6, lifeY - 10, 12, 20);
            }

            if (between) {
                g.setColor(Color.WHITE);
                g.setFont(new Font("Arial", Font.BOLD, 40));

                String text = "WAVE " + wave;

                // center it
                FontMetrics fm = g.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(text)) / 2;
                int y = getHeight() / 2;

                g.drawString(text, x, y);
            }

        }

        if (gameState.equals("gameOver")) {
            starfield.draw(g);
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 40));
            g.drawString("GAME OVER", 170, 300);

            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.PLAIN, 20));
            g.drawString("Press R to restart", 200, 380);
            g.drawString("Press H to view high scores", 160, 500);
            g.drawString("Score: " + score, 230, 420);
            g.drawString("High score: " + highScore, 210, 460);
        }

        if(gameState.equals("scores")){
            starfield.draw(g);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Times New Roman", Font.BOLD, 50));
            g.drawString("HIGH SCORES", 100, 75);
            g.setFont(new Font("Times New Roman", Font.BOLD, 25));
            for(int i = 0; i < ScoreList.size(); i++){
                Score s = ScoreList.get(i);
                String name = s.getName();
                String score = String.valueOf(s.getScore());
                g.drawString("Name", 50, 130);
                g.drawString("Score", 460, 130);
                g.drawString("Wave", 340, 130);
                while (name.length() < 10) name += " ";

                g.drawString((i+1) + ". " + name, 50, 170 + i * 40);
                g.drawString(score, 460, 170 + i * 40);
                g.drawString(String.valueOf(s.getWave()), 360, 170 + i * 40);


            }
            g.setFont(new Font("Arial", Font.PLAIN, 18));
            g.drawString("Press ESC to return", 200, 750);
        }

    }

    //helper method to sort the scores every time a player wishes to check the leaderboard, keeping the name associated with the score
    public void sortScoresDescending(ArrayList<Score> scoreList) {

        for (int i = 1; i < scoreList.size(); i++) {

            Score key = scoreList.get(i);
            int j = i - 1;

            while (j >= 0 && scoreList.get(j).getScore() < key.getScore()) {
                scoreList.set(j + 1, scoreList.get(j));
                j--;
            }

            scoreList.set(j + 1, key);
        }
    }

    //logic for when the key is types not pressed, used when inputting player name
    @Override
    public void keyTyped(KeyEvent e) {

        if (!gameState.equals("nameInput")){
            return;
        }

        if (ignoreNextTyped) {
            ignoreNextTyped = false;
            return;
        }

        char c = e.getKeyChar();

        if (Character.isLetterOrDigit(c) && currentName.length() < 15) {
            currentName += c;
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {

        int key = e.getKeyCode();

        //menu key input logic
        if (gameState.equals("menu")) {

            if (key == KeyEvent.VK_N) {
                currentName = "";
                gameState = "nameInput";
                ignoreNextTyped = true;
            }

            if (key == KeyEvent.VK_SPACE) {
                if (!activePlayer.equals("")) {
                    startGame();
                } else {
                    showNameWarning = true;
                    warningTimer = 120; // ~2 seconds at 60 FPS
                }
            }

            if (key == KeyEvent.VK_H) {
                gameState = "scores";
            }
        }

        // name of player key input logic
        else if (gameState.equals("nameInput")) {

            if (key == KeyEvent.VK_BACK_SPACE && currentName.length() > 0) {
                currentName = currentName.substring(0, currentName.length() - 1);
            }

            if (key == KeyEvent.VK_ENTER && currentName.length() > 0) {
                activePlayer = currentName;
                startGame();
            }

            if (key == KeyEvent.VK_ESCAPE) {
                gameState = "menu";
            }

            if(key == KeyEvent.VK_SPACE){
                gameState = "playing";
            }
        }

        //playing key input logic
        else if (gameState.equals("playing")) {

            if (key == KeyEvent.VK_LEFT) leftPressed = true;
            if (key == KeyEvent.VK_RIGHT) rightPressed = true;

            if (key == KeyEvent.VK_SPACE && !between) {
                bullets.add(new Bullet(player.getX(), player.getY() - 45, -10));
            }
        }

        //game over key input logic
        else if (gameState.equals("gameOver")) {

            if (key == KeyEvent.VK_R) {
                startGame();
            }

            if (key == KeyEvent.VK_H) {
                gameState = "scores";
            }
        }

        // scoreboard key input logic
        else if (gameState.equals("scores")) {

            if (key == KeyEvent.VK_ESCAPE) {
                gameState = "menu";
            }
        }
    }

    //when the game starts, all enemies, players, bullets, meteors, and deathanimations are cleared for a new game
    //score and lives are resent as well
    public void startGame() {
        enemies.clear();
        bullets.clear();
        enemyBullets.clear();
        animations.clear();
        meteors.clear();
        shockwaveActive = false;

        score = 0;
        wave = 1;
        lives = 3;

        player = new Player(250, 700);

        between = true;
        waveDelay = 60;


        gameState = "playing";
    }

    //enables smooth movement, gives the player the ability to stop after pressing a key
    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_LEFT){
            leftPressed = false;
        }
        if (e.getKeyCode() == KeyEvent.VK_RIGHT){
            rightPressed = false;
        }

    }

    //clears all bullets and meteors and spawns a wave with a number of enemies depedent on the wave number
    public void spawnWave() {

        bullets.clear();
        enemyBullets.clear();
        meteors.clear();
        int rows = 3 + wave / 2;   // grows slowly depending on the wave
        int cols = 6;              // with a fixed width

        int spacingX = 60;
        int spacingY = 50;

        int totalWidth = cols * spacingX;
        int startX = (getWidth() - totalWidth) / 2;

        int startY = 80;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {

                int x = startX + c * spacingX;
                int y = startY + r * spacingY;

                enemies.add(new Enemy(x, y));
            }
        }
    }

}

