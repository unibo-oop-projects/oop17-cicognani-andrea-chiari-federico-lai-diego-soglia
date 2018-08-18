package collision;

import static com.almasb.fxgl.app.DSLKt.inc;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.physics.CollisionHandler;
import factory.MowerType;

public class ColPlayerRock extends CollisionHandler {



	public ColPlayerRock() {
		super(MowerType.PLAYER, MowerType.ROCK);


	}


	@Override
	protected void onCollisionBegin(Entity player, Entity rock) {
		inc("gas", -5);
		inc("score", -150);
	}




}

