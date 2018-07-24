package controller;

import com.almasb.fxgl.app.FXGL;
import com.almasb.fxgl.app.listener.StateListener;
import com.almasb.fxgl.ui.ProgressBar;
import com.almasb.fxgl.ui.UIController;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import launcher.MowerApp;

/**
 * @author
 */
public class MowerUiController implements UIController, StateListener {

    @FXML
    private Pane root;

    private ProgressBar timeBar;

    @FXML
    private Label labelScore;

    @FXML
    private Label labelPercent;

    public Label getLabelScore() {
        return labelScore;
    }

    public Label getLabelPercent() {
        return labelPercent;
    }

    @Override
    public void init() {
        timeBar = new ProgressBar(false);
        timeBar.setHeight(50);
        timeBar.setTranslateX(0);
        timeBar.setTranslateY(100);
        timeBar.setRotate(-90);
        timeBar.setFill(Color.GREEN);
        timeBar.setLabelVisible(false);
        timeBar.setMaxValue(MowerApp.TIME_PER_LEVEL);
        timeBar.setMinValue(0);
        timeBar.setCurrentValue(MowerApp.TIME_PER_LEVEL);
        timeBar.currentValueProperty().bind(FXGL.getApp().getGameState().intProperty("gas"));

        root.getChildren().addAll(timeBar);



        labelScore.setFont(FXGL.getUIFactory().newFont(10));
        labelPercent.setFont(FXGL.getUIFactory().newFont(10));
    }

    @Override
    public void onUpdate(double tpf) {

    }
}
