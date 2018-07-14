package factory;


import com.almasb.fxgl.entity.*;
import com.almasb.fxgl.entity.components.CollidableComponent;
import com.almasb.fxgl.entity.view.EntityView;
import com.almasb.fxgl.physics.BoundingShape;
import com.almasb.fxgl.physics.HitBox;
import com.almasb.fxgl.texture.Texture;
import javafx.geometry.Point2D;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;


import static com.almasb.fxgl.app.DSLKt.texture;


import controller.PlayerControl;

public class MowerFactory implements TextEntityFactory{



	 @SpawnSymbol('1')
	    public Entity newBlock(SpawnData data) {

		 EntityView view = new EntityView(texture("wall.png"));

		 return Entities.builder()
	        		.from(data)
	                .type(MowerType.BLOCK)
	                .viewFromNodeWithBBox(view)
	                .renderLayer(RenderLayer.BACKGROUND)
	                .build();
	}


	/*@SpawnSymbol('1')
    public Entity newWall(SpawnData data) {
    	 EntityView view = new EntityView(texture("wall.png"));

    	return Entities.builder()
                .from(data)
                .type(MowerType.WALL)
                .viewFromNodeWithBBox(view)
                .renderLayer(RenderLayer.BACKGROUND)
                .build();
    }
*/

    @SpawnSymbol('0')
    public Entity newWeedPatch(SpawnData data) {
        EntityView view = new EntityView(texture("weedimage.png"));


        return Entities.builder()
                .from(data)
                .type(MowerType.WEED)
                .bbox(new HitBox("Main", BoundingShape.box(40, 40)))
                .viewFromNodeWithBBox(view)
                .renderLayer(RenderLayer.BACKGROUND)
                .with(new CollidableComponent(true))
                .build();
    }

    @SpawnSymbol('P')
    public Entity newPlayer(SpawnData data) {
        Texture view = texture("mower.png").toAnimatedTexture(2, Duration.seconds(0.33));

        return Entities.builder()
                .from(data)
                .type(MowerType.PLAYER)
                .bbox(new HitBox("PLAYER_BODY", new Point2D(2, 2), BoundingShape.box(36, 36)))
                .viewFromNode(view)
                .with(new CollidableComponent(true))
                .with(new PlayerControl())
                .build();
    }

    @SpawnSymbol('F')
    public Entity newFlowerPatch(SpawnData data) {
        EntityView view = new EntityView(texture("flowersimage.png"));
        view.setTranslateX(2.5);

        return Entities.builder()
                .from(data)
                .type(MowerType.FLOWER)
                .bbox(new HitBox("Main", BoundingShape.box(40, 40)))
                .viewFromNodeWithBBox(view)
                .renderLayer(RenderLayer.BACKGROUND)
                .with(new CollidableComponent(true))
                .build();
    }

    @SpawnSymbol('R')
    public Entity newRock(SpawnData data) {
        EntityView view = new EntityView(texture("rocksimage.png"));
        view.setTranslateX(2.5);

        return Entities.builder()
                .from(data)
                .type(MowerType.ROCK)
                .bbox(new HitBox("Main", BoundingShape.box(40, 40)))
                .viewFromNodeWithBBox(view)
                .renderLayer(RenderLayer.BACKGROUND)
                .with(new CollidableComponent(true))
                .build();
    }


    @Spawns("fuel")
    @SpawnSymbol('T')
    public Entity newTank(SpawnData data) {
        EntityView view = new EntityView(texture("fuelimage.png"));
        view.setTranslateX(2.5);

        return Entities.builder()
                .from(data)
                .type(MowerType.FUEL)
                .bbox(new HitBox("Main", BoundingShape.box(40, 40)))
                .viewFromNodeWithBBox(view)
                .renderLayer(RenderLayer.BACKGROUND)
                .with(new CollidableComponent(true))
                .build();
    }

	@Override
	public int blockHeight() {
		// TODO Auto-generated method stub
		return 40;
	}

	@Override
	public int blockWidth() {
		// TODO Auto-generated method stub
		return 40;
	}

	@Override
	public char emptyChar() {
		// TODO Auto-generated method stub
		return ' ';
	}



}