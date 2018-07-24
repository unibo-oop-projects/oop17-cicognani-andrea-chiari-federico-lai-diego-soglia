/*package com.myname.mygame;


import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.entity.Entities;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.input.Input;
import com.almasb.fxgl.input.UserAction;
import com.almasb.fxgl.settings.GameSettings;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import java.util.Map;
import controller.Controller;
public class BasicGameApp extends GameApplication {

Controller controller = new Controller();
Entity player;
    public static void main(String[] args) {
        launch(args);
    }


 /*   @Override
    protected void initGame() {
        player = Entities.builder()
                         .at(700, 800)
                         .viewFromNode(new Rectangle(250, 25, Color.BLUE))
                         .buildAndAttach(getGameWorld());
    }


    @Override
    protected void initUI() {
        Text textPixels = new Text();
        textPixels.setTranslateX(50); // x = 50
        textPixels.setTranslateY(100); // y = 100

        getGameScene().addUINode(textPixels); // add to the scene graph
    }

    @Override
    protected void initGameVars(Map<String, Object> vars) {
        vars.put("pixelsMoved", 0);
    }


	@Override
	protected void initSettings(GameSettings settings) {
		settings.setWidth(1600);
        settings.setHeight(1600);
        settings.setTitle("JavaMower");
        settings.setVersion("1.0");

	}




}
*/