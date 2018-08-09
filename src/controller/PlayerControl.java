
package controller;

import com.almasb.fxgl.app.FXGL;
import com.almasb.fxgl.entity.Entity;

import com.almasb.fxgl.entity.component.Component;
import com.almasb.fxgl.entity.components.BoundingBoxComponent;
import com.almasb.fxgl.entity.components.PositionComponent;
import com.almasb.fxgl.entity.components.RotationComponent;
import com.almasb.fxgl.entity.components.ViewComponent;
//import com.almasb.fxgl.extra.ai.pathfinding.AStarGrid;
//import com.almasb.fxgl.extra.ai.pathfinding.NodeState;
import com.almasb.fxgl.texture.AnimatedTexture;
import com.almasb.fxgl.texture.AnimationChannel;

import factory.MowerType;
import javafx.animation.FadeTransition;
import javafx.util.Duration;
import launcher.MowerApp;

import java.util.List;
import java.util.Random;

public class PlayerControl extends Component {
    private PositionComponent position;
    private BoundingBoxComponent bbox;
    private ViewComponent view;
    private RotationComponent rotation;

    private MoveDirection moveDir = MoveDirection.UP;

    private AnimatedTexture texture, textureY;
    private AnimationChannel animIdle, animWalk, animIdleY, animWalkY;


    public PlayerControl() {
        //animIdle = new AnimationChannel("mowerX.png", 3, 48, 45, Duration.seconds(0.2), 0, 0);
        //animWalk = new AnimationChannel("mowerX.png", 3, 48, 45, Duration.seconds(0.2), 0, 2);
        animIdleY = new AnimationChannel("mower.png", 3, 40, 40, Duration.seconds(0.2), 0, 2);
        animWalkY = new AnimationChannel("mower.png", 3, 40, 40, Duration.seconds(0.2), 0, 2);
        texture = new AnimatedTexture(animIdleY);

    }

    public MoveDirection getMoveDirection() {
        return moveDir;
    }

    private double speed = 0;

    @Override
    public void onUpdate(double tpf) {
        speed = tpf * 60;

        if (position.getX() < 0) {
            position.setX(MowerApp.BLOCK_SIZE * MowerApp.MAP_SIZE_X - bbox.getWidth() - 5);
        }

        if (bbox.getMaxXWorld() > MowerApp.BLOCK_SIZE * MowerApp.MAP_SIZE_X) {
            position.setX(0);
        }
    }

    public void turbo() {
        speed = 2;
    }

    public void up() {
        moveDir = MoveDirection.UP;

        move(0, -5 * speed);

        rotation.setValue(180);
        view.getView().setScaleX(1);
    }

    public void down() {
        moveDir = MoveDirection.DOWN;

        move(0, 5 * speed);

        rotation.setValue(0);
        view.getView().setScaleX(1);
    }

    public void left() {
        moveDir = MoveDirection.LEFT;

        move(-5 * speed,0);

        view.getView().setScaleX(-1);
        rotation.setValue(90);
    }

    public void right() {
        moveDir = MoveDirection.RIGHT;

        move(5 * speed,0);

        view.getView().setScaleX(1);
        rotation.setValue(270);
    }

    /*private void playFadeAnimation() {
        FadeTransition ft = new FadeTransition(Duration.seconds(0.5), view.getView());
        ft.setFromValue(1);
        ft.setToValue(0);
        ft.setAutoReverse(true);
        ft.setCycleCount(2);
        ft.play();
    }*/

    private List<Entity> blocks;

    private void move(double dx, double dy) {
        if (!getEntity().isActive())
            return;

        if (blocks == null) {
            blocks = FXGL.getApp().getGameWorld().getEntitiesByType(MowerType.BLOCK);
        }

        double mag = Math.sqrt(dx * dx + dy * dy);
        long length = Math.round(mag);

        double unitX = dx / mag;
        double unitY = dy / mag;

        for (int i = 0; i < length; i++) {
            position.translate(unitX, unitY);

            boolean collision = false;

            for (int j = 0; j < blocks.size(); j++) {
                if (blocks.get(j).getBoundingBoxComponent().isCollidingWith(bbox)) {
                    collision = true;
                    break;
                }
            }

            if (collision) {
                position.translate(-unitX, -unitY);
                break;
            }
        }
    }
}
