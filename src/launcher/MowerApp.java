package launcher;

import com.almasb.fxgl.app.ApplicationMode;

import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.entity.Entities;
import com.almasb.fxgl.entity.Entity;

import com.almasb.fxgl.entity.Level;

import com.almasb.fxgl.extra.ai.pathfinding.AStarGrid;

import com.almasb.fxgl.extra.ai.pathfinding.NodeState;

import com.almasb.fxgl.input.UserAction;
import com.almasb.fxgl.parser.text.TextLevelParser;
import com.almasb.fxgl.settings.GameSettings;

import com.almasb.fxgl.ui.UI;

import collision.ColPlayerFlower;
import collision.ColPlayerFuel;
import collision.ColPlayerRock;
import collision.ColPlayerWeed;

import com.almasb.fxgl.entity.TextEntityFactory;

//import com.almasb.fxglgames.pacman.collision.PlayerCoinHandler;

//import com.almasb.fxglgames.pacman.collision.PlayerEnemyHandler;

import controller.PlayerControl;
import factory.MowerFactory;
import factory.MowerType;



import javafx.scene.input.KeyCode;

import javafx.util.Duration;



import java.util.Map;



import static com.almasb.fxgl.app.DSLKt.geti;

import static com.almasb.fxgl.app.DSLKt.inc;



/**

 *

 *

 *

 *

 *

 *

 */

public class MowerApp extends GameApplication {


	private Entity player;

	 public static final int BLOCK_SIZE = 40;

	 public static final int MAP_SIZE = 21;


	public static void main(String[] args) {
	    launch(args);
	}

    @Override
    protected void initSettings(GameSettings settings) {

    	settings.setWidth(840);
        settings.setHeight(500);
        settings.setCloseConfirmation(true);
        settings.setTitle("Basic Game App");
        settings.setVersion("0.1");

    }

    private AStarGrid grid;

    public AStarGrid getGrid() {
        return grid;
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

    }
    /*
    @Override

    protected void initPhysics() {

        getPhysicsWorld().addCollisionHandler(new ColPlayerFlower());

        getPhysicsWorld().addCollisionHandler(new ColPlayerFuel());

        getPhysicsWorld().addCollisionHandler(new ColPlayerRock());

        getPhysicsWorld().addCollisionHandler(new ColPlayerWeed());

    }
	*/

    @Override
    protected void initInput() {
        getInput().addAction(new UserAction("Right") {
            @Override
            protected void onAction() {
                player.getComponent(PlayerControl.class).moveRight();
            }
        }, KeyCode.D);

        getInput().addAction(new UserAction("Left") {
            @Override
            protected void onAction() {
                player.getComponent(PlayerControl.class).moveLeft();
            }
        }, KeyCode.A);

        getInput().addAction(new UserAction("Up") {
            @Override
            protected void onAction() {
                player.getComponent(PlayerControl.class).moveUp();
            }
        }, KeyCode.W);

        getInput().addAction(new UserAction("Down") {
            @Override
            protected void onAction() {
                player.getComponent(PlayerControl.class).moveDown();
            }
        }, KeyCode.S);

    }




  /*  public static final int BLOCK_SIZE = 40;



    public static final int MAP_SIZE = 21;



    private static final int UI_SIZE = 200;



    // seconds

    public static final int TIME_PER_LEVEL = 100;



    public Entity getPlayer() {

//        return getGameWorld().getSingleton(PacmanType.PLAYER).get();

    }



    public PlayerControl getPlayerControl() {

 //       return getPlayer().getComponent(PlayerControl.class);

    }



    private AStarGrid grid;



    public AStarGrid getGrid() {

        return grid;

    }



    @Override

    protected void initSettings(GameSettings settings) {

        settings.setWidth(MAP_SIZE * BLOCK_SIZE + UI_SIZE);

        settings.setHeight(MAP_SIZE * BLOCK_SIZE);

        settings.setTitle("Reverse Pac-man");

        settings.setVersion("0.1");

        settings.setProfilingEnabled(false);

        settings.setApplicationMode(ApplicationMode.DEVELOPER);

    }



    @Override

    protected void initInput() {

        getInput().addAction(new UserAction("Up") {

            @Override

            protected void onAction() {

                getPlayerControl().up();

            }

        }, KeyCode.W);



        getInput().addAction(new UserAction("Down") {

            @Override

            protected void onAction() {

                getPlayerControl().down();

            }

        }, KeyCode.S);



        getInput().addAction(new UserAction("Left") {

            @Override

            protected void onAction() {

                getPlayerControl().left();

            }

        }, KeyCode.A);



        getInput().addAction(new UserAction("Right") {

            @Override

            protected void onAction() {

                getPlayerControl().right();

            }

        }, KeyCode.D);



        getInput().addAction(new UserAction("Teleport") {

            @Override

            protected void onActionBegin() {



                if (getGameState().getInt("teleport") > 0) {

                    getGameState().increment("teleport", -1);

  //                  getPlayerControl().teleport();

                }

            }

        }, KeyCode.F);

    }



    @Override

    protected void initGameVars(Map<String, Object> vars) {

        vars.put("score", 0);

        vars.put("coins", 0);

        vars.put("teleport", 0);

        vars.put("time", TIME_PER_LEVEL);

    }



    @Override

    protected void initGame() {

        MowerFactory factory = new MowerFactory();



        getGameWorld().addEntityFactory(factory);



     TextLevelParser parser = new TextLevelParser(factory);



        Level level = parser.parse("pacman_level0.txt");

        getGameWorld().setLevel(level);



        // init the A* underlying grid and mark nodes where blocks are as not walkable

        grid = new AStarGrid(MAP_SIZE, MAP_SIZE);

        getGameWorld().getEntitiesByType(MowerType.BLOCK)

                .stream()

                .map(Entity::getPosition)

                .forEach(point -> {

                    int x = (int) point.getX() / BLOCK_SIZE;

                    int y = (int) point.getY() / BLOCK_SIZE;



                    grid.setNodeState(x, y, NodeState.NOT_WALKABLE);

                });



        // find out number of coins

        getGameState().setValue("coins", getGameWorld().getEntitiesByType(MType.COIN).size());



        getMasterTimer().runAtInterval(

                () -> inc("time", -1),

                Duration.seconds(1)

        );



        getGameState().<Integer>addListener("time", (old, now) -> {

            if (now == 0) {

                onPlayerKilled();

            }

        });

    }



    @Override

    protected void initPhysics() {

        getPhysicsWorld().addCollisionHandler(new PlayerCoinHandler());

        getPhysicsWorld().addCollisionHandler(new PlayerEnemyHandler());

    }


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



    public void onCoinPickup() {

        inc("coins", -1);

        inc("score", +50);



        if (geti("score") % 2000 == 0) {

            inc("teleport", +1);

        }



        if (geti("coins") == 0) {

            gameOver();

        }

    }



    private boolean requestNewGame = false;



    public void onPlayerKilled() {

        requestNewGame = true;

    }



    private void gameOver() {

        getDisplay().showMessageBox("Demo Over. Press OK to exit", this::exit);

    }



    public static void main(String[] args) {

        launch(args);

    }
*/
}