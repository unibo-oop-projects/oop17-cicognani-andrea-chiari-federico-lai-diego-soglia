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
import com.almasb.fxgl.parser.text.TextLevelParser;
import com.almasb.fxgl.physics.CollisionHandler;
import com.almasb.fxgl.settings.GameSettings;
import com.almasb.fxgl.time.TimerAction;
import com.almasb.fxgl.ui.ProgressBar;
import com.almasb.fxgl.ui.UI;
import com.almasb.fxgl.ui.UIController;
import com.sun.javafx.geom.Rectangle;

import collision.ColPlayerFlower;
import collision.ColPlayerFuel;
import collision.ColPlayerRock;
import collision.ColPlayerWeed;
import controller.PlayerControl;
import factory.MowerFactory;
import factory.MowerType;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static com.almasb.fxgl.app.DSLKt.geti;
import static com.almasb.fxgl.app.DSLKt.inc;

/**
 * Java Mower Launcher
 */
public class MowerApp extends GameApplication {

	public static final int BLOCK_SIZE = 40;

	public static final int MAP_SIZE = 21;

	private static final int UI_SIZE = 200;

	private Entity player, wall, fuel;

	// seconds
	public static final int TIME_PER_LEVEL = 20;
	public static final int FUEL_SPAWN_TIME = 5;
	private int MAX = 400;

	private Text uiText;

	private int randomFuelPos() {
		int randomPos = ThreadLocalRandom.current().nextInt(0, MAX + 1);
		return randomPos;
	}


	//variabili per provare gli spawn della tanica
	private int XFUELPOS = randomFuelPos(); //era 300

	private int YFUELPOS = randomFuelPos(); //era 300


	public Entity getPlayer() {
		return getGameWorld().getSingleton(MowerType.PLAYER).get();
	}

	public PlayerControl getPlayerControl() {
		return getPlayer().getComponent(PlayerControl.class);

	}

	private AStarGrid grid;

	public AStarGrid getGrid() {
		return grid;
	}

	@Override
	protected void initSettings(GameSettings settings) {
		settings.setWidth(840);
		settings.setHeight(440);
		settings.setWidth(MAP_SIZE * BLOCK_SIZE + UI_SIZE);
		settings.setHeight(MAP_SIZE * BLOCK_SIZE);
		settings.setTitle("Java Mower");
		settings.setVersion("v0.1");
		settings.setCloseConfirmation(true);
		settings.setProfilingEnabled(false);
		settings.setApplicationMode(ApplicationMode.DEVELOPER);
		settings.setIntroEnabled(false);
		settings.setMenuEnabled(true);

	}

	protected void initUI(){
	    uiText = new Text();
	    uiText.setTranslateX(1000);
	    uiText.setTranslateY(0);
	    uiText.setFont(Font.font(18));
	    System.out.println(uiText);

	    //uiText.textProperty(geti("score"));

	    //getSceneManager().addUINodes(uiText);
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
		vars.put("time", TIME_PER_LEVEL);
	}

	@Override
	protected void initGame() {
		MowerFactory factory = new MowerFactory();

		getGameWorld().addEntityFactory(factory);

		TextLevelParser parser = new TextLevelParser(factory);

		Level level = parser.parse("map2.txt");
		getGameWorld().setLevel(level);

		// init the A* underlying grid and mark nodes where blocks are as not
		// walkable
		grid = new AStarGrid(MAP_SIZE, MAP_SIZE);

		 getGameWorld().getEntitiesByType(MowerType.BLOCK)
		 	.stream()
		 	.map(Entity::getPosition)
		 	.forEach(point -> {
		 			int x = (int) point.getX() / BLOCK_SIZE;
		 			int y = (int) point.getY() / BLOCK_SIZE;

		 			grid.setNodeState(x, y, NodeState.NOT_WALKABLE);
         });

		getGameState().setValue("weedtiles", getGameWorld().getEntitiesByType(MowerType.WEED).size());


		getMasterTimer().runAtInterval(() -> {
			inc("time", -1);
			System.out.println("Tempo rimanente: " + geti("time"));
			getGameState().<Integer>addListener("time", (old, now) -> {
				if (now <= 0) {
					onPlayerKilled();
				}
			});

		}, Duration.seconds(1));

		//spawn iniziale della tanica
		getMasterTimer().runOnceAfter(() -> {
			getGameWorld().spawn("fuel", XFUELPOS,YFUELPOS );
			XFUELPOS = randomFuelPos();
			YFUELPOS = randomFuelPos();
		}, Duration.seconds(FUEL_SPAWN_TIME));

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
				System.out.println("Raccolto erba, score attuale: " + geti("score"));
				weed.removeFromWorld();
			}
		});

		getPhysicsWorld().addCollisionHandler(new CollisionHandler(MowerType.PLAYER, MowerType.ROCK) {

			// order of types is the same as passed into the constructor
			@Override
			protected void onCollisionBegin(Entity player, Entity rock) {
				inc("time", -5);
				inc("score", -150);
				System.out.println("Passato su un sasso, score attuale: " + geti("score"));
			}
		});

		getPhysicsWorld().addCollisionHandler(new CollisionHandler(MowerType.PLAYER, MowerType.FLOWER) {

			// order of types is the same as passed into the constructor
			@Override
			protected void onCollisionBegin(Entity player, Entity flower) {
				inc("time", -3);
				inc("score", -50);
				System.out.println("Tagliato fiore, score attuale: " + geti("score"));
				flower.removeFromWorld();
			}
		});

		getPhysicsWorld().addCollisionHandler(new CollisionHandler(MowerType.PLAYER, MowerType.FUEL) {

			// order of types is the same as passed into the constructor
			@Override
			protected void onCollisionBegin(Entity player, Entity fuel) {

				getGameState().setValue("time", TIME_PER_LEVEL);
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

	}

	/*
	 * @Override protected void initPhysics() {
	 * getPhysicsWorld().addCollisionHandler(new ColPlayerFlower());
	 * getPhysicsWorld().addCollisionHandler(new ColPlayerFuel());
	 * getPhysicsWorld().addCollisionHandler(new ColPlayerRock());
	 * getPhysicsWorld().addCollisionHandler(new ColPlayerWeed()); }
	 */
	private ProgressBar timeBar;

	/*
	 * private PacmanUIController uiController;
	 *
	 * @Override protected void initUI() { uiController = new
	 * PacmanUIController();
	 * getStateMachine().getPlayState().addStateListener(uiController);
	 *
	 * UI ui = getAssetLoader().loadUI("pacman_ui.fxml", uiController);
	 * ui.getRoot().setTranslateX(MAP_SIZE * BLOCK_SIZE);
	 *
	 * uiController.getLabelScore().textProperty().bind(getGameState().
	 * intProperty("score").asString("Score:\n[%d]"));
	 * uIController.getLabelTeleport().textProperty().bind(getGameState().
	 * intProperty("teleport").asString("Teleports:\n[%d]"));
	 *
	 * getGameScene().addUI(ui); }
	 *
	 * @Override protected void onPostUpdate(double tpf) { if (requestNewGame) {
	 * requestNewGame = false;
	 * getStateMachine().getPlayState().removeStateListener(uiController);
	 * startNewGame(); } }
	 *
	 */

	private boolean requestNewGame = false;

	// GAMEOVER, BENZINA FINITA
	public void onPlayerKilled() {
		getDisplay().showMessageBox("Benzina finita. Mi dispiace!", this::exit);
		requestNewGame = true;
	}

	private void gameOver() {
		// VITTORIA, TUTTA L'ERBA � STATA TAGLIATA
		getDisplay().showMessageBox("Hai tagliato tutta l'erba in tempo, congratulazioni!", this::exit);

	}

	public static void main(String[] args) {
		launch(args);
	}
}