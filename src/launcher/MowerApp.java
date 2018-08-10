package launcher;

import com.almasb.fxgl.app.ApplicationMode;
import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.entity.Entities;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.entity.Level;
import com.almasb.fxgl.entity.components.CollidableComponent;
import com.almasb.fxgl.extra.ai.pathfinding.AStarGrid;
import com.almasb.fxgl.extra.ai.pathfinding.NodeState;
import com.almasb.fxgl.input.UserAction;
import com.almasb.fxgl.io.FS;
import com.almasb.fxgl.parser.text.TextLevelParser;
import com.almasb.fxgl.physics.CollisionHandler;
import com.almasb.fxgl.settings.GameSettings;
import com.almasb.fxgl.time.TimerAction;
import com.almasb.fxgl.ui.ProgressBar;
import com.almasb.fxgl.ui.UI;
import com.almasb.fxgl.ui.UIController;
import com.sun.javafx.geom.Rectangle;
import com.almasb.fxgl.app.FXGL;
import com.almasb.fxgl.input.Input;

import collision.ColPlayerFlower;
import collision.ColPlayerFuel;
import collision.ColPlayerRock;
import collision.ColPlayerWeed;
import controller.PlayerControl;
import controller.MowerUiController;
import factory.MenuFactory;
import factory.MowerFactory;
import factory.MowerType;
import javafx.application.ConditionalFeature;
import javafx.scene.effect.Effect;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.util.Duration;
import launcher.Menu;
import scoreboard.Scoreboard;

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

	private Entity player, wall, fuel;

	// seconds
	public static final int TIME_PER_LEVEL = 20;
	public static final int FUEL_SPAWN_TIME = 5;

	private int MAX = 400;
	public static int total;

	private int highScore;
	private String highScoreName;

	private Scoreboard savedData = null;

	private Text uiText;
	private AStarGrid grid;

	// variabili per provare gli spawn della tanica
	private int XFUELPOS = randomFuelPos(); // era 300

	private int YFUELPOS = randomFuelPos(); // era 300

	// variabili per gestione dei livelli
	private String[] CMmapSelection = {"map1.txt", "maptry.txt", "map2.txt", "map3.txt"};
	private String[] HMmapSelection = {"Hardmap1.txt", "Hardmap2.txt", "Hardmap3.txt"};
	private int gameLevel = 0;
	public static boolean gameMode = false;
	boolean gameOver = false;


	private int randomFuelPos() {
		int randomPos = ThreadLocalRandom.current().nextInt(0, MAX + 1);
		return randomPos;
	}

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

	        FXGL.getAudioPlayer().loopBGM("bgm.mp3");}

	@Override
	protected void initSettings(GameSettings settings) {
		settings.setWidth(MAP_SIZE_X * BLOCK_SIZE);
		settings.setHeight(MAP_SIZE_Y * BLOCK_SIZE);
		settings.setTitle("Java Mower");
		settings.setVersion("v0.1");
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
		ui.getRoot().setTranslateX(MAP_SIZE_X /* BLOCK_SIZE */);

		uiController.getLabelScore().textProperty().bind(getGameState().intProperty("score").asString("Score:\n%d"));

		getGameScene().addUI(ui);

		// uiText.textProperty(geti("score"));

		// getSceneManager().addUINodes(uiText);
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
	}

	@Override
	protected void initGame() {

		// we have to use file system directly, since we are running without
		// menus
		FS.<Scoreboard>readDataTask(SAVE_DATA_NAME).onSuccess(data -> savedData = data).onFailure(ignore -> {
		}).run();

		initGame(savedData == null ? new Scoreboard("CPU", ACHIEVEMENT_MASTER_SCORER) : savedData);
	}

	private void mapSelector(String map) {
		MowerFactory factory = new MowerFactory();
		getGameWorld().addEntityFactory(factory);
		TextLevelParser parser = new TextLevelParser(factory);
		Level level = parser.parse(map);
		getGameWorld().setLevel(level);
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
			getGameWorld().spawn("fuel", XFUELPOS, YFUELPOS);
			XFUELPOS = randomFuelPos();
			YFUELPOS = randomFuelPos();
		}, Duration.seconds(FUEL_SPAWN_TIME));

		getGameWorld().spawn("grass", getPlayer().getPosition());

	}

	private void initGame(Scoreboard data) {

		mapSelector(getMapByMode());

		highScoreName = data.getName();
		highScore = data.getHighScore();

		// init the A* underlying grid and mark nodes where blocks are as not
		// walkable
		grid = new AStarGrid(MAP_SIZE_X, MAP_SIZE_Y);

		getGameWorld().getEntitiesByType(MowerType.BLOCK).stream().map(Entity::getPosition).forEach(point -> {
			int x = (int) point.getX() / BLOCK_SIZE;
			int y = (int) point.getY() / BLOCK_SIZE;

			grid.setNodeState(x, y, NodeState.NOT_WALKABLE);
		});

		getGameState().setValue("weedtiles", getGameWorld().getEntitiesByType(MowerType.WEED).size());
		total = geti("weedtiles");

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
				System.out.println(total);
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
					getGameWorld().spawn("fuel", XFUELPOS, YFUELPOS);
					XFUELPOS = ThreadLocalRandom.current().nextInt(0, MAX + 1);
					YFUELPOS = ThreadLocalRandom.current().nextInt(0, MAX + 1);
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
				int xrandpos = ThreadLocalRandom.current().nextInt(0, MAX + 1);
				int yrandpos = ThreadLocalRandom.current().nextInt(0, MAX + 1);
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
				showGameOver();
			}
		});
	}

	private String getMapByMode(){
		return gameMode ? HMmapSelection[gameLevel] : CMmapSelection[gameLevel];
	}

	private String[] getGameMode(){
		return gameMode ? HMmapSelection : CMmapSelection;
	}


	//resets all paramethers required and loads new levels
	private void nextMap(){
		if(gameLevel>=getGameMode().length){
			gameLevel=0;
			showGameOver();
		}else{
		getGameWorld().clear();
		mapSelector(getMapByMode());
		getGameWorld().getEntitiesCopy().forEach(Entity::removeFromWorld);
		getMasterTimer().clear();
		timerStart();
		getGameState().setValue("gas", TIME_PER_LEVEL);
		getGameState().setValue("weedtiles", getGameWorld().getEntitiesByType(MowerType.WEED).size());
		total = geti("weedtiles");
		initUI();
		}
	}

	private void gameOver() {
		// VITTORIA, TUTTA L'ERBA � STATA TAGLIATA
		getDisplay().showMessageBox("Hai tagliato tutta l'erba in tempo, congratulazioni!", () -> {
			gameLevel++;
			nextMap();
		});

	}

// GAMEOVER, BENZINA FINITA
	public void onPlayerKilled() {
		getDisplay().showMessageBox("Benzina finita. Mi dispiace!", () -> {
			showGameOver();
		});
	}

	private void showGameOver() {
		getDisplay().showConfirmationBox("Demo Over. Play Again?", yes -> {
			if (yes) {
				getGameWorld().getEntitiesCopy().forEach(Entity::removeFromWorld);
				if(gameMode){
					nextMap();
				} else {
					gameOver = false;
					gameLevel=0;
					startNewGame();
				}
			} else {
				int score = getGameState().getInt("score");
				if (score > highScore) {
					getDisplay().showInputBox("High Score! Enter your name", playerName -> {
						// we have to use file system directly, since we are
						// running without menus
						FS.writeDataTask(new Scoreboard(playerName, score), SAVE_DATA_NAME).run();
						exit();
					});
				} else {
					exit();
				}
			}
		});
	}

	public static void main(String[] args) {
		launch(args);
	}
}