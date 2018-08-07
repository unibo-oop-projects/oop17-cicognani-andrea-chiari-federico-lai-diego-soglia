package scoreboard;

import java.io.Serializable;

public class Scoreboard implements Serializable {
	 private static final long serialVersionUID = 1L;

	 	private final String name;
	    private final int highScore;

	    public Scoreboard(String name, int highScore) {
	        this.name = name;
	        this.highScore = highScore;
	    }

	    public String getName() {
	        return name;
	    }

	    public int getHighScore() {
	        return highScore;
	    }

}




