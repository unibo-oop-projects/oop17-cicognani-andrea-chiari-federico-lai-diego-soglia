package launcher;

import com.almasb.fxgl.app.ApplicationMode;
import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.entity.Level;
import com.almasb.fxgl.entity.components.CollidableComponent;
import com.almasb.fxgl.extra.ai.pathfinding.AStarGrid;
import com.almasb.fxgl.extra.ai.pathfinding.NodeState;
import com.almasb.fxgl.input.UserAction;
import com.almasb.fxgl.parser.text.TextLevelParser;
import com.almasb.fxgl.physics.CollisionHandler;
import com.almasb.fxgl.scene.FXGLMenu;
import com.almasb.fxgl.settings.GameSettings;
import com.almasb.fxgl.ui.UI;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.almasb.fxgl.app.FXGL;

import controller.PlayerControl;
import controller.MowerUiController;
import factory.MenuFactory;
import factory.MowerFactory;
import factory.MowerType;
import gamemode.RandomMap;
import gamemode.SpawnPosition;
import javafx.scene.input.KeyCode;
import javafx.util.Duration;
import scoreboard.Scoreboard;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static com.almasb.fxgl.app.DSLKt.geti;
import static com.almasb.fxgl.app.DSLKt.inc;

/**
 * Java Mower Launcher
 */
public class MowerApp extends GameApplication {

	public static final int BLOCK_SIZE = 40;
	public static final int MAP_SIZE_X = 21;
	public static final int MAP_SIZE_Y = 11;

	public static final String SAVE_DATA_NAME = "./hiscore.dat";
	public static final int ACHIEVEMENT_MASTER_SCORER = 1000;

	public static final int XRANDPOS = 0;
	public static final int YRANDPOS = 0;

	boolean exit=false;

	// seconds
	public static final int TIME_PER_LEVEL = 20;
	public static final int FUEL_SPAWN_TIME = 5;

	private static final int MIN = 2;
	private static final int MAX = 10;


	private int highScore;
	private String highScoreName;

	//private Scoreboard savedData = null;
	private ArrayList <Scoreboard > scorelist = new ArrayList <>();

	private AStarGrid grid;

	// variabili per provare gli spawn della tanica
	private int XFUELPOS = (SpawnPosition.getXCoo())*40;
	private int YFUELPOS = (SpawnPosition.getXCoo())*40;

	// variabili per gestione dei livelli
	private String[] CMmapSelection = {"map1.txt", "maptry.txt", "map2.txt", "map3.txt"};
	private int gameLevel = 0;
	public static boolean gameMode = false;
	boolean gameOver = false;

	public Entity getPlayer() {
		return getGameWorld().getSingleton(MowerType.PLAYER).get();
	}

	public PlayerControl getPlayerControl() {
		return getPlayer().getComponent(PlayerControl.class);

	}

	public AStarGrid getGrid() {
		return grid;
	}



	// background music (menu and in game)
	@Override
	protected void preInit() {
	        getAudioPlayer().setGlobalSoundVolume(0.4);
	        getAudioPlayer().setGlobalMusicVolume(0.1);

	        FXGL.getAudioPlayer().loopBGM("bgm.mp3");


	        Gson gson = new Gson();

			  try {

			   BufferedReader br = new BufferedReader(
			     new FileReader("score.json"));
			   //convert the json string back to object

			   Type ScoreboardListType = new TypeToken<ArrayList<Scoreboard>>(){}.getType();
			   List<Scoreboard> scoreboardlist = gson.fromJson(br, ScoreboardListType);
			   this.scorelist=(ArrayList<Scoreboard>) scoreboardlist;
			  } catch (IOException e) {
			   e.printStackTrace();
			  }





	}

	@Override
	protected void initSettings(GameSettings settings) {

		settings.setWidth(MAP_SIZE_X * BLOCK_SIZE);
		settings.setHeight(MAP_SIZE_Y * BLOCK_SIZE);
		settings.setTitle("Java Mower");
		settings.setCloseConfirmation(true);
		settings.setApplicationMode(ApplicationMode.DEVELOPER);
		settings.setIntroEnabled(false);
		settings.setMenuEnabled(true);
		settings.setSceneFactory(new MenuFactory());

	}

	private MowerUiController uiController;

	protected void initUI() {
		uiController = new MowerUiController();
		getStateMachine().getPlayState().addStateListener(uiController);

		UI ui = getAssetLoader().loadUI("mower_ui.fxml", uiController);
		ui.getRoot().setTranslateX(MAP_SIZE_X);

		uiController.getLabelScore().textProperty().bind(getGameState().intProperty("score").asString("Score:\n%d"));
		uiController.getPercentBar().maxValueProperty().bind(getGameState().intProperty("total"));
		getGameScene().addUI(ui);
	}

	@Override
	protected void initInput() {
		getInput().addAction(new UserAction("Up") {
			@Override
			protected void onAction() {
				getPlayerControl().up();
			}
		}, KeyCode.UP);

		getInput().addAction(new UserAction("Down") {
			@Override
			protected void onAction() {
				getPlayerControl().down();
			}
		}, KeyCode.DOWN);

		getInput().addAction(new UserAction("Left") {
			@Override
			protected void onAction() {
				getPlayerControl().left();
			}
		}, KeyCode.LEFT);

		getInput().addAction(new UserAction("Right") {
			@Override
			protected void onAction() {
				getPlayerControl().right();
			}
		}, KeyCode.RIGHT);

		getInput().addAction(new UserAction("Turbo") {
			@Override
			protected void onAction() {
				getPlayerControl().turbo();
			}
		}, KeyCode.SPACE);

	}

	@Override
	protected void initGameVars(Map<String, Object> vars) {
		vars.put("score", 0);
		vars.put("weedtiles", 0);
		vars.put("gas", TIME_PER_LEVEL);
		vars.put("total", 0);
	}
/*
	@Override
	protected void initGame() {

		// we have to use file system directly, since we are running without
		// menus
		FS.<Scoreboard>readDataTask(SAVE_DATA_NAME).onSuccess(data -> savedData = data).onFailure(ignore -> {
		}).run();

		initGame(savedData == null ? new Scoreboard("CPU", ACHIEVEMENT_MASTER_SCORER) : savedData);
	}
*/
	private void mapSelector(String map) {
		MowerFactory factory = new MowerFactory();
		getGameWorld().addEntityFactory(factory);
		TextLevelParser parser = new TextLevelParser(factory);
		Level level = parser.parse(map);
		getGameWorld().setLevel(level);
	}

	public void fuelSpawnPosition(){
		new SpawnPosition("src/assets/text/", getMapByMode());
		XFUELPOS = (SpawnPosition.getXCoo()-1)*BLOCK_SIZE;
		YFUELPOS = (SpawnPosition.getYCoo()-1)*BLOCK_SIZE;
		getGameWorld().spawn("fuel", XFUELPOS, YFUELPOS);
		System.out.println("xpos" + XFUELPOS + "ypos" + YFUELPOS);
	}

	private void timerStart(){
		getMasterTimer().runAtInterval(() -> {
			inc("gas", -1);
			System.out.println("Tempo rimanente: " + geti("gas"));
			getGameState().<Integer>addListener("gas", (old, now) -> {
				if (now <= 0) {
					gameOver=true;
				}
			});
			if(gameOver==true){
				showGameOver();
			}

		}, Duration.seconds(1));

		// spawn iniziale della tanica
		getMasterTimer().runOnceAfter(() -> {
			fuelSpawnPosition();
		}, Duration.seconds(FUEL_SPAWN_TIME));

		getGameWorld().spawn("grass", getPlayer().getPosition());

	}

	protected void initGame(/*Scoreboard data*/) {


		mapSelector(getMapByMode());

		//highScoreName = data.getName();
		//highScore = data.getHighScore();

		// init the A* underlying grid and mark nodes where blocks are as not
		// walkable
		grid = new AStarGrid(MAP_SIZE_X, MAP_SIZE_Y);

		getGameWorld().getEntitiesByType(MowerType.BLOCK).stream().map(Entity::getPosition).forEach(point -> {
			int x = (int) point.getX() / BLOCK_SIZE;
			int y = (int) point.getY() / BLOCK_SIZE;

			grid.setNodeState(x, y, NodeState.NOT_WALKABLE);
		});

		getGameState().setValue("weedtiles", getGameWorld().getEntitiesByType(MowerType.WEED).size());
		getGameState().setValue("total", getGameWorld().getEntitiesByType(MowerType.WEED).size());
		//timers start
		timerStart();

		// playerControl = new PlayerControl();
	}

	// v Collisions v

	@Override
	protected void initPhysics() {
		getPhysicsWorld().addCollisionHandler(new CollisionHandler(MowerType.PLAYER, MowerType.WEED) {

			// order of types is the same as passed into the constructor
			@Override
			protected void onCollisionBegin(Entity player, Entity weed) {

				inc("weedtiles", -1);
				inc("score", +50);

				if (geti("weedtiles") == 0) {
					gameOver();
				}
				System.out.println("Raccolto erba" + geti("weedtiles")+", score attuale: " + geti("score"));
				System.out.println(geti("total"));
				getGameWorld().spawn("grass", weed.getX(), weed.getY());
				weed.removeFromWorld();
			}
		});

		getPhysicsWorld().addCollisionHandler(new CollisionHandler(MowerType.PLAYER, MowerType.ROCK) {

			// order of types is the same as passed into the constructor
			@Override
			protected void onCollisionBegin(Entity player, Entity rock) {
				inc("gas", -5);
				inc("score", -150);
				System.out.println("Passato su un sasso, score attuale: " + geti("score"));
			}
		});

		getPhysicsWorld().addCollisionHandler(new CollisionHandler(MowerType.PLAYER, MowerType.FLOWER) {

			// order of types is the same as passed into the constructor
			@Override
			protected void onCollisionBegin(Entity player, Entity flower) {
				inc("gas", -3);
				inc("score", -50);
				System.out.println("Tagliato fiore, score attuale: " + geti("score"));
				getGameWorld().spawn("grass", flower.getX(), flower.getY());
				flower.removeFromWorld();
			}
		});

		getPhysicsWorld().addCollisionHandler(new CollisionHandler(MowerType.PLAYER, MowerType.FUEL) {

			// order of types is the same as passed into the constructor
			@Override
			protected void onCollisionBegin(Entity player, Entity fuel) {

				getGameState().setValue("gas", TIME_PER_LEVEL);
				inc("score", +75);
				System.out.println("Presa tanica, ora hai: " + geti("weedtiles") + " come livello di benzina"
						+ ", score attuale:  " + geti("score"));
				getMasterTimer().runOnceAfter(() -> {
					fuelSpawnPosition();
				}, Duration.seconds(FUEL_SPAWN_TIME));

				fuel.removeFromWorld();
			}
		});

		getPhysicsWorld().addCollisionHandler(new CollisionHandler(MowerType.PLAYER, MowerType.BLOCK) {

			// order of types is the same as passed into the constructor
			@Override
			protected void onCollisionBegin(Entity player, Entity block) {
				block.addComponent(new CollidableComponent(false));
			}
		});


		getPhysicsWorld().addCollisionHandler(new CollisionHandler(MowerType.PLAYER, MowerType.GRAVEL) {

			// order of types is the same as passed into the constructor
			@Override
			protected void onCollisionBegin(Entity player, Entity gravel) {

				inc("gas", -5);
				inc("score", -50);
				System.out.println("Tagliato fiore, score attuale: " + geti("score"));
				gravel.removeFromWorld();
				for(int x = 0; x<4; x++){
				int xrandpos = (ThreadLocalRandom.current().nextInt(MIN, MAX + 10))*BLOCK_SIZE;
				int yrandpos = (ThreadLocalRandom.current().nextInt(MIN, MAX))*BLOCK_SIZE;
				getGameWorld().spawn("sgravel", xrandpos, yrandpos);
				getGameWorld().spawn("grass", gravel.getX(), gravel.getY());

				}
			}
		});

		getPhysicsWorld().addCollisionHandler(new CollisionHandler(MowerType.PLAYER, MowerType.SGRAVEL) {

			// order of types is the same as passed into the constructor
			@Override
			protected void onCollisionBegin(Entity player, Entity sgravel) {

				inc("gas", -3);
				inc("score", -50);
				sgravel.removeFromWorld();

			}
		});

		getPhysicsWorld().addCollisionHandler(new CollisionHandler(MowerType.PLAYER, MowerType.WATER) {


			@Override
			protected void onCollisionBegin(Entity player, Entity water) {
				getDisplay().showMessageBox("Oh no, you fell into the water. Game over!", () -> {
					showGameOver();
				});
			}
		});
	}
	public String getMapByMode(){
		if(gameMode){
			new RandomMap("src/assets/text/");
			return "RandomMap.txt";
		}else{
			return CMmapSelection[gameLevel];
		}
	}


	//resets all paramethers required and loads new levels
	private void nextMap(){
		if(gameMode==false){
			if(gameLevel>=CMmapSelection.length){
				gameLevel=0;
				showGameOver();
			}
		}
		getGameWorld().clear();
		mapSelector(getMapByMode());
		getMasterTimer().clear();
		timerStart();
		getGameState().setValue("gas", TIME_PER_LEVEL);
		getGameState().setValue("weedtiles", getGameWorld().getEntitiesByType(MowerType.WEED).size());
		getGameState().setValue("total", getGameWorld().getEntitiesByType(MowerType.WEED).size());
		initUI();
	}

	private void gameOver() {
		// VITTORIA, TUTTA L'ERBA � STATA TAGLIATA
		getDisplay().showMessageBox("Level completed, well done!", () -> {
			gameLevel++;
			nextMap();
		});

	}

// GAMEOVER, BENZINA FINITA
	public void onPlayerKilled() {
		getDisplay().showMessageBox("Out of fuel. Game over!", () -> {
			showGameOver();
		});
	}

	private void showGameOver() {

		scorelist.ensureCapacity(10);
		int score = getGameState().getInt("score");
		Scoreboard newscore = new Scoreboard(Menu.getProfileName(),score);


		if(scorelist.size() == 10){
			if(scorelist.get(9).getHighScore()<newscore.getHighScore()){
				scorelist.remove(9);
				scorelist.add(newscore);
			}
		}
		else{
			scorelist.add(newscore);
		}

		Collections.sort(scorelist, new Comparator<Scoreboard>() {
	        @Override public int compare(Scoreboard s1, Scoreboard s2) {
	            return s2.getHighScore() - s1.getHighScore();
	        }
		 });


		Gson gson = new Gson();
		String json = gson.toJson(scorelist);
		try {
			   //write converted json data to a file named "CountryGSON.json"
			   FileWriter writer = new FileWriter("score.json");
			   writer.write(json);
			   writer.close();

			  } catch (IOException e) {
			   e.printStackTrace();
			  }




		getDisplay().showConfirmationBox("Play Again?", yes -> {
			if (yes) {
				getGameWorld().getEntitiesCopy().forEach(Entity::removeFromWorld);
				gameOver = false;
				gameLevel=0;
				startNewGame();
			} else {
				exit();
			}
		});

	}

	public static void main(String[] args) {
		launch(args);
	}
}