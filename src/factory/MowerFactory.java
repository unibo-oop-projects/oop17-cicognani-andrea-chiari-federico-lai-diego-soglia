package factory;

import com.almasb.fxgl.entity.*;
import com.almasb.fxgl.entity.components.CollidableComponent;
import com.almasb.fxgl.entity.view.EntityView;
import com.almasb.fxgl.physics.BoundingShape;
import com.almasb.fxgl.physics.HitBox;
import com.almasb.fxgl.physics.PhysicsComponent;
import com.almasb.fxgl.texture.Texture;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

import javafx.geometry.Point2D;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import launcher.MowerApp;

import static com.almasb.fxgl.app.DSLKt.texture;

import com.almasb.fxgl.app.FXGL;

import controller.PlayerControl;

public class MowerFactory implements TextEntityFactory {

    @SpawnSymbol('1')
    public Entity newBlock(SpawnData data) {
        EntityView view = new EntityView(texture("wall.png"));

        return Entities.builder().from(data).type(MowerType.BLOCK).viewFromNodeWithBBox(view)
                .renderLayer(RenderLayer.BACKGROUND).build();

    }


    @Spawns("grass")
	@SpawnSymbol(' ')
    public Entity newGrass(SpawnData data) {
        EntityView view = new EntityView(texture("grassimage.png"));

        return Entities.builder().from(data).type(MowerType.GRASS).viewFromNodeWithBBox(view)
                .renderLayer(RenderLayer.BACKGROUND).build();

    }


    @SpawnSymbol('0')
    public Entity newWeedPatch(SpawnData data) {
        EntityView view = new EntityView(texture("weedimage.png"));

        return Entities.builder().from(data).type(MowerType.WEED).bbox(new HitBox("Main", BoundingShape.box(40, 40)))
                .viewFromNodeWithBBox(view).renderLayer(RenderLayer.BACKGROUND).with(new CollidableComponent(true))
                .build();
    }

    @SpawnSymbol('P')
    public Entity newPlayer(SpawnData data) {
        // Texture view = texture("mower.png").toAnimatedTexture(2, Duration.seconds(0.33));
        Texture view = texture("mower.png").toAnimatedTexture(3, Duration.seconds(0.33));

        return Entities.builder().from(data).type(MowerType.PLAYER)
                //.bbox(new HitBox("PLAYER_BODY", new Point2D(2, 2), BoundingShape.box(36, 36))).viewFromNode(view)
                .bbox(new HitBox("PLAYER_BODY", new Point2D(2, 2), BoundingShape.box(33, 33))).viewFromNode(view)
                .with(new CollidableComponent(true)).with(new PlayerControl()).build();
    }

    @SpawnSymbol('F')
    public Entity newFlowerPatch(SpawnData data) {
        EntityView view = new EntityView(texture("flowersimageV2.png"));
        view.setTranslateX(2.5);

        return Entities.builder().from(data).type(MowerType.FLOWER).bbox(new HitBox("Main", BoundingShape.box(40, 40)))
                .viewFromNodeWithBBox(view).renderLayer(RenderLayer.BACKGROUND).with(new CollidableComponent(true))
                .build();
    }

    @SpawnSymbol('R')
    public Entity newRock(SpawnData data) {
        EntityView view = new EntityView(texture("rocksimageV2.png"));
        view.setTranslateX(2.5);

        return Entities.builder().from(data).type(MowerType.ROCK).bbox(new HitBox("Main", BoundingShape.box(40, 40)))
                .viewFromNodeWithBBox(view).renderLayer(RenderLayer.BACKGROUND).with(new CollidableComponent(true))
                .build();
    }

    @Spawns("fuel")
    @SpawnSymbol('T')
    public Entity newTank(SpawnData data) {
        EntityView view = new EntityView(texture("fuelimage.png"));
        view.setTranslateX(2.5);

        FXGL.getAudioPlayer().playSound("spawn.wav");

        return Entities.builder().from(data).type(MowerType.FUEL).bbox(new HitBox("Main", BoundingShape.box(40, 40)))
                .viewFromNodeWithBBox(view).renderLayer(RenderLayer.BACKGROUND).with(new CollidableComponent(true))
                .build();
    }


    @SpawnSymbol('G')
    public Entity newGravel(SpawnData data) {
        EntityView view = new EntityView(texture("gravel.png"));
        view.setTranslateX(2.5);

        return Entities.builder().from(data).type(MowerType.GRAVEL).bbox(new HitBox("Main", BoundingShape.box(40, 40)))
                .viewFromNodeWithBBox(view).renderLayer(RenderLayer.BACKGROUND).with(new CollidableComponent(true))
                .build();
    }

    @Spawns("sgravel")
    public Entity newSGravel(SpawnData data) {
        EntityView view = new EntityView(texture("rocksimage.png"));
        view.setTranslateX(2.5);

        return Entities.builder().from(data).type(MowerType.SGRAVEL).bbox(new HitBox("Main", BoundingShape.box(40, 40)))
                .viewFromNodeWithBBox(view).renderLayer(RenderLayer.BACKGROUND).with(new CollidableComponent(true))
                .build();
    }

    @SpawnSymbol('W')
    public Entity newWater(SpawnData data) {
        EntityView view = new EntityView(texture("water.png"));
        view.setTranslateX(2.5);

        return Entities.builder().from(data).type(MowerType.WATER).bbox(new HitBox("Main", BoundingShape.box(40, 40)))
                .viewFromNodeWithBBox(view).renderLayer(RenderLayer.BACKGROUND).with(new CollidableComponent(true))
                .build();
    }


    @Override
    public int blockHeight() {

        return 40;
    }

    @Override
    public int blockWidth() {

        return 40;
    }

    @Override
    public char emptyChar() {

        return ' ';
    }

}