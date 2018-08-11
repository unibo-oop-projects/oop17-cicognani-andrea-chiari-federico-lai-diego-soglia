package gamemode;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.concurrent.ThreadLocalRandom;

public class RandomMap {

	static final private String[][] block1 = {{"F", "0", "0", "F"}, {"F", "0", "0", "F"}, {"F", "0", "0", "F"}, {"F", "0", "0", "F"}};
	static final private String[][] block2 = {{"0", "0", "0", "0"}, {"0", "0", "0", "0"}, {"0", "R", "R", "0"}, {"0", "R", "R", "0"}};
	static final private String[][] block3 = {{"0", "0", "0", "0"}, {"0", "W", "W", "0"}, {"0", "W", "W", "0"}, {"0", "0", "0", "0"}};
	static final private String[][] block4 = {{"R", "R", "R", "R"}, {"0", "F", "F", "0"}, {"0", "0", "0", "0"}, {"0", "0", "0", "0"}};
	static final private String[][] block5 = {{"0", "0", "0", "0"}, {"0", "0", "0", "0"}, {"G", "G", "G", "G"}, {"G", "G", "G", "G"}};
	static final private String[][] block6 = {{"0", "W", "W", "W"}, {"0", "0", "0", "W"}, {"0", "0", "0", "W"}, {"0", "0", "0", "0"}};
	static final private String[][] block7 = {{"0", "F", "0", "0"}, {"0", "0", "0", "W"}, {"G", "0", "0", "0"}, {"0", "0", "R", "0"}};
	static final private String[][] block8 = {{"F", "F", "0", "0"}, {"F", "R", "R", "0"}, {"F", "R", "R", "0"}, {"R", "R", "0", "0"}};
	static final private String[][] block9 = {{"F", "F", "0", "0"}, {"F", "0", "0", "0"}, {"0", "0", "0", "R"}, {"0", "0", "R", "R"}};
	static final private String[][] block10 = {{"0", "G", "G", "0"}, {"0", "G", "G", "0"}, {"0", "G", "G", "0"}, {"0", "G", "G", "0"}};
	static final private String[][] block11 = {{"W", "R", "0", "0"}, {"R", "R", "0", "F"}, {"0", "0", "0", "G"}, {"0", "F", "G", "G"}};
	static final private String[][] block12 = {{"R", "R", "R", "0"}, {"R", "0", "0", "0"}, {"R", "0", "R", "R"}, {"0", "0", "R", "R"}};
	static final private String[][] block13 = {{"0", "0", "0", "0"}, {"0", "W", "R", "0"}, {"0", "F", "G", "0"}, {"0", "0", "0", "0"}};
	static final private String[][] block14 = {{"R", "R", "F", "0"}, {"F", "0", "0", "0"}, {"0", "0", "0", "F"}, {"0", "F", "R", "R"}};
	static final private String[][] block15 = {{"0", "0", "0", "0"}, {"0", "0", "0", "0"}, {"0", "W", "W", "0"}, {"0", "W", "W", "0"}};
	static final private String[][] block16 = {{"0", "0", "0", "0"}, {"0", "F", "F", "0"}, {"0", "F", "F", "0"}, {"0", "F", "F", "0"}};



	private static final String name = "RandomMap.txt";
	private static final int rows = 11;
	private static final int min = 1;
	private static final int max = 16;
	private String[][] firstBlock;
	private String[][] secondBlock;
	private String[][] thirdBlock;
	private String[][] fourthBlock;
	private String[] line = new String[4];
	private String path;

	public RandomMap(String path) {
		
		this.path = path;

		try {
			File file = new File(path + name);
		    if(!file.exists()){
			   	file.createNewFile();
			   	System.out.println("Il file è creato in " + path + name);
			}
		    BufferedWriter bw = new BufferedWriter(new FileWriter(file));
		    randomSelector();
		 
		    
			for(int i = 0; i < rows ; i++){
			  	bw.write(writeLine(i));
			  	bw.newLine();
			}
		  			
			bw.close();
		}
		catch (Exception e) {
		}
	}

	public String getPath() {
		return path;
	}

	public String writeLine(int i){
		if((i==0) || (i==10)){
			return "111111111111111111111";
		}else if(i==5){
			randomSelector();
			return "1000000000P0000000001";
		}else if ((0<i) && (i<5)){
			return line[i-1];
		}
		return line[i-6]; //caso tra 6 e 9
	}

	public String lineMaker(int n){
		String firstRow = firstBlock[n][0] + firstBlock[n][1] + firstBlock[n][2] + firstBlock[n][3];
		String secondRow = secondBlock[n][0] + secondBlock[n][1] + secondBlock[n][2] + secondBlock[n][3];
		String thirdRow = thirdBlock[n][0] + thirdBlock[n][1] + thirdBlock[n][2] + thirdBlock[n][3];
		String fourthRow = fourthBlock[n][0] + fourthBlock[n][1] + fourthBlock[n][2] + fourthBlock[n][3];
		return "1" + firstRow + "0" + secondRow + "0" + thirdRow + "0" + fourthRow + "1";
	}

	public String[][] randomBlock(){
		int randomNum = ThreadLocalRandom.current().nextInt(min, max + 1);
		switch(randomNum){
	    case 1:
	        return block1;
	    case 2:
	    	return block2;
	    case 3:
	        return block3;
	    case 4:
	        return block4;
	    case 5:
	        return block5;
	    case 6:
	        return block6;
	    case 7:
	        return block7;
	    case 8:
	    	return block8;
	    case 9:
	        return block9;
	    case 10:
	    	return block10;
	    case 11:
	        return block11;
	    case 12:
	        return block12;
	    case 13:
	        return block13;
	    case 14:
	        return block14;
	    case 15:
	        return block15;
	    case 16:
	    	return block16;
		}
		return block12;
	}

	private void randomSelector(){
		firstBlock=randomBlock();
		secondBlock=randomBlock();
		thirdBlock=randomBlock();
		fourthBlock=randomBlock();
				
		for(int i = 0; i<4; i++){
			line[i] = lineMaker(i);
		}
	}

}