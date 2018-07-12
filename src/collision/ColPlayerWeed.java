package collision;

import com.almasb.fxgl.app.FXGL;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.physics.CollisionHandler;
import factory.MowerType;
import launcher.MowerApp;
import model.JMowerApp;

import com.almasb.fxgl.app.GameApplication;



	public class ColPlayerWeed extends CollisionHandler {

	    private MowerApp app;

	    public ColPlayerWeed() {
	        super(MowerType.PLAYER, MowerType.WEED);

	        app = (MowerApp) FXGL.getApp();
	    }

	    @Override
	    protected void onCollisionBegin(Entity player, Entity coin) {

	//        app.onWeedcut();
	        coin.removeFromWorld();
	    }
	}