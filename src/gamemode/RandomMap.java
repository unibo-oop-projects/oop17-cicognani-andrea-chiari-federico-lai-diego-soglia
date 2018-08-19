package gamemode;

import java.util.concurrent.ThreadLocalRandom;

public class RandomMap {

	private static final int min = 1;
	private static final int max = 16;
	private String[][] firstBlock;
	private String[][] secondBlock;
	private String[][] thirdBlock;
	private String[][] fourthBlock;
	private int positionX=0;
	private int positionY=1;
	private String[] block= new String[128];
	private boolean ready = false;
	private int pos=-1;
	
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
	
	public boolean getReady(){
		return ready;
	}
	
	public void setNotReady(){
		ready = false;
	}
	
	public void randomMapReset(){
		 positionX=0;
		 positionY=1;
	}
	
	public int getXPosition(){
		
		positionX++;
		if(positionX>=20){
			positionY++;
			positionX=0;
		}
		
		if(positionX%5==0){
			positionX++;
		}
		return positionX;
	}
	
	public int getYPosition(){
		if(positionY>=10){
			randomMapReset();
			ready=true;
		}
		if(positionY%5==0){
			positionY++;
		}
		return positionY;
	}
	
	public String getSpawnEntity() {
		if(pos<127){
			pos++;
		}
		System.out.println(pos);
		return block[pos];
	}
	
	private void mapComposer(){
		for(int j=0; j<4; j++){
			for(int i=0; i<4; i++){
				pos++;
				block[pos] = firstBlock[i][j];
			}
			for(int i = 0; i<4; i++){
				pos++;
				block[pos] = secondBlock[i][j];
			}
			for(int i = 0; i<4; i++){
				pos++;
				block[pos] = thirdBlock[i][j];
			}
			for(int i = 0; i<4; i++){
				pos++;
				block[pos] = fourthBlock[i][j];
			}
		}
		System.out.println("exit");
	}
	
	private void blockComposer(){
		 firstBlock = randomBlock();
		 secondBlock = randomBlock();
		 thirdBlock = randomBlock();
		 fourthBlock = randomBlock();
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
	
	public void mapCreation(){
		blockComposer();
		mapComposer();
		blockComposer();
		mapComposer();
		pos=-1;
	}
	
}


