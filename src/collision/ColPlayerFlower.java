/**
 * This class implements collisions between player and flowers on the map.
 *
 * @param MowerType.PLAYER, MowerType.FLOWER
 * @return void?
 */

package collision;

import com.almasb.fxgl.app.FXGL;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.physics.CollisionHandler;
import factory.MowerType;
import model.JMowerApp;

import com.almasb.fxgl.app.GameApplication;
public class ColPlayerFlower extends CollisionHandler {



	    private JMowerApp app;

	    public ColPlayerFlower() {
	        super(MowerType.PLAYER, MowerType.FLOWER);

	        app = (JMowerApp) FXGL.getApp();
	    }

	    @Override
	    protected void onCollisionBegin(Entity player, Entity flower) {

	        app.flowerCut();
	        flower.removeFromWorld();
	    }

}
