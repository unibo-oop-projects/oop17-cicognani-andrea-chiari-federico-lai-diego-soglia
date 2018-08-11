package gamemode;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.concurrent.ThreadLocalRandom;

public class SpawnPosition {
	private static final int min = 2;
	private static final int max = 10;
	private String pos = "1";
	private static int XCoo;
	private static int YCoo;
	int randomCol = 0;
	int randomRow = 0;
	private String path;
	private String name;

	public SpawnPosition(String path, String name) {
		super();
		this.setPath(path);
		this.setName(name);

		try {
			File file = new File(path + name);
			if (!file.exists()) {
				System.out.println("ERRORE, il file non esiste");
			}
			BufferedReader br = new BufferedReader(new FileReader(file));

			do {
					randomCol = ThreadLocalRandom.current().nextInt(min, max + 11);
					randomRow = ThreadLocalRandom.current().nextInt(min, max + 1);
				

				for (int i = 0; i < randomRow; i++) {
					pos = br.readLine();
				}

				br.close();
				br = new BufferedReader(new FileReader(file));
				System.out.println("in pos di deve essere nulla o: " + pos.charAt(randomCol));
			} while (!(pos.charAt(randomCol) == '0'));

			YCoo = randomRow;
			XCoo = randomCol;

			br.close();
		} catch (Exception e) {
		}

	}

	public void setPath(String path) {
		this.path = path;
	}

	public void setName(String name) {
		this.name = name;
	}

	public static int getXCoo() {
		return XCoo;
	}

	public static int getYCoo() {
		return YCoo;
	}
}