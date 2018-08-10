package gamemode;

public class ClassicMode {
	
	private String[] mapSelection = { "map1.txt", "maptry.txt", "map2.txt", "map3.txt"};
	private int gameLevel = 0;
	
	public String getMap(){
		return mapSelection[gameLevel];
	}
	
	public String getNextMap(){
		gameLevel++;
		return getMap();
	}
	
	public String getMapAfterLose(){
		return getFirstMap();
	}
	
	public String getFirstMap(){
		gameLevel=0;
		return getMap();
	}
	
	

}
