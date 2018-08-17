package scoreboard;


public class Scoreboard {


	 	private final String name;
	    private final int score;

	    public Scoreboard(String name, int highScore) {
	        this.name = name;
	        this.score = highScore;
	    }

	    public String getName() {
	        return name;
	    }

	    public int getHighScore() {
	        return score;
	    }

	    public String toString(){
	        String tot = this.name + ". Score:" + this.score ;
	        return tot;
	    }

}




