package collision;


import com.almasb.fxgl.app.FXGL;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.physics.CollisionHandler;
import factory.MowerType;
import launcher.MowerApp;
public class ColPlayerWater extends CollisionHandler {

	private MowerApp app;

	public ColPlayerWater() {
		super(MowerType.PLAYER, MowerType.WATER);

		 app = (MowerApp) FXGL.getApp();

	}



	@Override
	protected void onCollisionBegin(Entity player, Entity water) {
		app.getDisplay().showMessageBox("Oh no, you fell into the water. Game over!", () -> {
			app.setGameOver(true);
		});
	}
}

