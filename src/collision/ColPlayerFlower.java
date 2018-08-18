package collision;


import static com.almasb.fxgl.app.DSLKt.inc;
import com.almasb.fxgl.app.FXGL;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.physics.CollisionHandler;
import factory.MowerType;
import launcher.MowerApp;
public class ColPlayerFlower extends CollisionHandler {

	private MowerApp app;

	public ColPlayerFlower() {
		super(MowerType.PLAYER, MowerType.FLOWER);

		 app = (MowerApp) FXGL.getApp();

	}


	@Override
	protected void onCollisionBegin(Entity player, Entity flower) {
		inc("gas", -3);
		inc("score", -50);
		app.getGameWorld().spawn("grass", flower.getX(), flower.getY());
		flower.removeFromWorld();
	}

}

