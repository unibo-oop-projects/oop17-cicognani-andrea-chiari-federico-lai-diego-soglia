package launcher;

import com.almasb.fxgl.app.ApplicationMode;
import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.entity.Level;
import com.almasb.fxgl.extra.ai.pathfinding.AStarGrid;
import com.almasb.fxgl.extra.ai.pathfinding.NodeState;
import com.almasb.fxgl.input.UserAction;
import com.almasb.fxgl.parser.text.TextLevelParser;
import com.almasb.fxgl.physics.CollisionHandler;
import com.almasb.fxgl.settings.GameSettings;
import com.almasb.fxgl.time.TimerAction;
import com.almasb.fxgl.ui.UI;

import collision.ColPlayerFlower;
import collision.ColPlayerFuel;
import collision.ColPlayerRock;
import collision.ColPlayerWeed;
import controller.PlayerControl;
import factory.MowerFactory;
import factory.MowerType;
import javafx.scene.input.KeyCode;
import javafx.util.Duration;

import java.util.Map;

import static com.almasb.fxgl.app.DSLKt.geti;
import static com.almasb.fxgl.app.DSLKt.inc;

/**
 * This is a basic demo of Pacman.
 *
 * Assets taken from opengameart.org
 * (Carlos Alface 2014 kalface@gmail.com, http://c-toy.blogspot.pt/).
 *
 * @author Almas Baimagambetov (AlmasB) (almaslvl@gmail.com)
 */
public class MowerApp extends GameApplication {

    public static final int BLOCK_SIZE = 40;

    public static final int MAP_SIZE = 21;

    private static final int UI_SIZE = 200;

    // seconds
    public static final int TIME_PER_LEVEL = 100;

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
        //settings.setWidth(MAP_SIZE * BLOCK_SIZE + UI_SIZE);
        //settings.setHeight(MAP_SIZE * BLOCK_SIZE);
        settings.setTitle("Reverse Pac-man");
        settings.setVersion("0.4");
        settings.setCloseConfirmation(true);
        settings.setProfilingEnabled(false);
        settings.setApplicationMode(ApplicationMode.DEVELOPER);

    }



    @Override
    protected void initInput() {
        getInput().addAction(new UserAction("Up") {
            @Override
            protected void onAction() {
                getPlayerControl().moveUp();
            }
        }, KeyCode.UP);

        getInput().addAction(new UserAction("Down") {
            @Override
            protected void onAction() {
                getPlayerControl().moveDown();
            }
        }, KeyCode.DOWN);

        getInput().addAction(new UserAction("Left") {
            @Override
            protected void onAction() {
                getPlayerControl().moveLeft();
            }
        }, KeyCode.LEFT);

        getInput().addAction(new UserAction("Right") {
            @Override
            protected void onAction() {
                getPlayerControl().moveRight();
            }
        }, KeyCode.RIGHT);

    }

    @Override
    protected void initGameVars(Map<String, Object> vars) {
        vars.put("score", 0);
        vars.put("coins", 0);
        vars.put("time", TIME_PER_LEVEL);
    }

    @Override
    protected void initGame() {
        MowerFactory factory = new MowerFactory();

        getGameWorld().addEntityFactory(factory);

        TextLevelParser parser = new TextLevelParser(factory);

        Level level = parser.parse("map2.txt");
        getGameWorld().setLevel(level);

        // init the A* underlying grid and mark nodes where blocks are as not walkable
        grid = new AStarGrid(MAP_SIZE, MAP_SIZE);
        getGameWorld().getEntitiesByType(MowerType.WALL)
                .stream()
                .map(Entity::getPosition)
                .forEach(point -> {
                    int x = (int) point.getX() / BLOCK_SIZE;
                    int y = (int) point.getY() / BLOCK_SIZE;

                    grid.setNodeState(x, y, NodeState.NOT_WALKABLE);
                });

        getGameState().setValue("coins", getGameWorld().getEntitiesByType(MowerType.WEED).size());

        getMasterTimer().runAtInterval(
                () -> inc("time", -1),
                Duration.seconds(1)
        );

        getMasterTimer().runAtInterval(() -> {
        	gameOver();
        }, Duration.millis(10000));

        getGameState().<Integer>addListener("time", (old, now) -> {
            if (now == 0) {
                onPlayerKilled();
            }
        });
    }


    @Override
    protected void initPhysics() {
        getPhysicsWorld().addCollisionHandler(new CollisionHandler(MowerType.PLAYER, MowerType.WEED) {

            // order of types is the same as passed into the constructor
            @Override
            protected void onCollisionBegin(Entity player, Entity weed) {

            	inc("coins", -1);
                inc("score", +50);



                if (geti("coins") == 0) {
                    gameOver();
                }
            	weed.removeFromWorld();
            }
        });
    }

  /*  @Override
    protected void initPhysics() {
        getPhysicsWorld().addCollisionHandler(new ColPlayerFlower());
        getPhysicsWorld().addCollisionHandler(new ColPlayerFuel());
        getPhysicsWorld().addCollisionHandler(new ColPlayerRock());
        getPhysicsWorld().addCollisionHandler(new ColPlayerWeed());
    }
    */



  /*
    private PacmanUIController uiController;

    @Override
    protected void initUI() {
        uiController = new PacmanUIController();
        getStateMachine().getPlayState().addStateListener(uiController);

        UI ui = getAssetLoader().loadUI("pacman_ui.fxml", uiController);
        ui.getRoot().setTranslateX(MAP_SIZE * BLOCK_SIZE);

        uiController.getLabelScore().textProperty().bind(getGameState().intProperty("score").asString("Score:\n[%d]"));
        uiController.getLabelTeleport().textProperty().bind(getGameState().intProperty("teleport").asString("Teleports:\n[%d]"));

        getGameScene().addUI(ui);
    }

    @Override
    protected void onPostUpdate(double tpf) {
        if (requestNewGame) {
            requestNewGame = false;
            getStateMachine().getPlayState().removeStateListener(uiController);
            startNewGame();
        }
    }

*/



    private boolean requestNewGame = false;

    public void onPlayerKilled() {
        requestNewGame = true;
    }

    private void gameOver() {
        getDisplay().showMessageBox("Hai perso coglione ahahahahah", this::exit);
    }

    public static void main(String[] args) {
        launch(args);
    }
}