package collision;

import static com.almasb.fxgl.app.DSLKt.inc;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.physics.CollisionHandler;
import factory.MowerType;


public class ColPlayerSgravel extends CollisionHandler {


	public ColPlayerSgravel() {
		super(MowerType.PLAYER, MowerType.SGRAVEL);

	}

	@Override
	protected void onCollisionBegin(Entity player, Entity sgravel) {

		inc("gas", -3);
		inc("score", -50);
		sgravel.removeFromWorld();

	}


}

