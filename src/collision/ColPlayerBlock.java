package collision;

import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.entity.components.CollidableComponent;
import com.almasb.fxgl.physics.CollisionHandler;
import factory.MowerType;


public class ColPlayerBlock extends CollisionHandler {


	public ColPlayerBlock() {
		super(MowerType.PLAYER, MowerType.BLOCK);


	}


	@Override
	protected void onCollisionBegin(Entity player, Entity block) {
		block.addComponent(new CollidableComponent(false));
	}



}

