package collision;

import com.almasb.fxgl.app.FXGL;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.physics.CollisionHandler;
import factory.MowerType;
import model.JMowerApp;

import com.almasb.fxgl.app.GameApplication;
public class ColPlayerFuel extends CollisionHandler {



	    private JMowerApp app;

	    public ColPlayerFuel() {
	        super(MowerType.PLAYER, MowerType.FUEL);

	        app = (JMowerApp) FXGL.getApp();
	    }

	    @Override
	    protected void onCollisionBegin(Entity player, Entity fuel) {

	        app.onFuelPickup();
	        fuel.removeFromWorld();
	    }

}