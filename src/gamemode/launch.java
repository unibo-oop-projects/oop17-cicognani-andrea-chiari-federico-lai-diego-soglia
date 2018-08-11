package gamemode;

public class launch {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		new SpawnPosition("src/assets/text/", "map2.txt");
		System.out.println(SpawnPosition.getXCoo() + " " + SpawnPosition.getYCoo());
	}

}
