//score class to store a players score and their name for an easier time dealing with sorting logic
public class Score{
    String name;
    int score;
    int wave;

    public Score(String name, int score, int wave) {
        this.name = name;
        this.score = score;
        this.wave = wave;
    }

    public int getScore() {
        return score;
    }

    public String getName() {
        return name;
    }

    public int getWave(){
        return wave;
    }
}