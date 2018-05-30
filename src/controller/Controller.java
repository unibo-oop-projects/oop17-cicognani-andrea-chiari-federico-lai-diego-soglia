package controller;

import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.input.Input;
import com.almasb.fxgl.input.UserAction;
import com.almasb.fxgl.settings.GameSettings;
import com.almasb.fxgl.entity.Entity;
import javafx.scene.input.KeyCode;

public class Controller extends GameApplication {

	private Entity player;

	protected void initInput() {
        Input input = getInput();

        input.addAction(new UserAction("Move Right") {

            protected void onAction() {

            	player.translateX(5); // move right 5 pixels
            }
        }, KeyCode.RIGHT);

        input.addAction(new UserAction("Move Left") {
            @Override
            protected void onAction() {

                player.translateX(-5); // move left 5 pixels
            }
        }, KeyCode.LEFT);

        input.addAction(new UserAction("Move Up") {
            @Override
            protected void onAction() {
                player.translateY(-5); // move up 5 pixels
            }
        }, KeyCode.UP);

        input.addAction(new UserAction("Move Down") {
            @Override
            protected void onAction() {
                player.translateY(5); // move down 5 pixels
            }
        }, KeyCode.DOWN);
    }

	  @Override
	    protected void initSettings(GameSettings settings) {

	    	settings.setWidth(1600);
	        settings.setHeight(1600);
	        settings.setTitle("JavaMower");
	        settings.setVersion("1.0");
	    }

}
