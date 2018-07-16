package controller;

import com.almasb.fxgl.core.math.FXGLMath;
import com.almasb.fxgl.entity.component.Component;
import com.almasb.fxgl.texture.AnimatedTexture;
import com.almasb.fxgl.texture.AnimationChannel;

import javafx.util.Duration;



public class PlayerControl extends Component {

	    private int speedX = 0;
	    private int speedY = 0;

	    private static final int SPEED  = 160;
	    private static final int TURBO = 200;


	    private AnimatedTexture texture, textureY;
	    private AnimationChannel animIdle, animWalk, animIdleY, animWalkY;


	    public PlayerControl() {
	        //animIdle = new AnimationChannel("mowerX.png", 3, 48, 45, Duration.seconds(0.2), 0, 0);
	        //animWalk = new AnimationChannel("mowerX.png", 3, 48, 45, Duration.seconds(0.2), 0, 2);
	        animIdleY = new AnimationChannel("mower.png", 3, 40, 40, Duration.seconds(0.2), 0, 2);
	        animWalkY = new AnimationChannel("mower.png", 3, 40, 40, Duration.seconds(0.2), 0, 2);
	        texture = new AnimatedTexture(animIdleY);

	    }

	    @Override
	    public void onAdded() {
	        entity.setView(texture);

	    }

	    @Override
	    public void onUpdate(double tpf) {
	        getEntity().translateX(speedX * tpf);
	        getEntity().translateY(speedY * tpf);

	        if (speedX != 0) {

	            if (texture.getAnimationChannel() == animIdleY) {
	                texture.loopAnimationChannel(animWalkY);
	            }

	            speedX = (int) (speedX * 0.9);

	            if (FXGLMath.abs(speedX) < 1) {
	                speedX = 0;
	                texture.loopAnimationChannel(animIdleY);
	            }
	        }

	        if (speedY != 0) {

	            if (texture.getAnimationChannel() == animIdleY) {
	                texture.loopAnimationChannel(animWalkY);
	            }

	            speedY = (int) (speedY * 0.9);

	            if (FXGLMath.abs(speedY) < 1) {
	                speedY = 0;
	                texture.loopAnimationChannel(animIdleY);
	            }
	        }
	    }

	    public void moveRight() {

	    	getEntity().setRotation(270);
	    	speedX = SPEED;
	        speedY = 0;


	    }

	    public void moveLeft() {

	    	getEntity().setRotation(90);
	    	speedX = -SPEED;
	        speedY = 0;

	    }

	    public void moveUp() {
	    	getEntity().setRotation(180);
	    	speedX = 0;
	        speedY = -SPEED;

	    }

	    public void moveDown() {
	    	getEntity().setRotation(0);
	    	speedX = 0;
	        speedY = SPEED;

	    }


	    public void turbo(){



	    if(speedX == 0 && speedY == 0){

	    }else{
	    	if(speedX == 0 ){

	    		if(speedY > 0){
	    			speedX = 0;
	    	        speedY = SPEED + TURBO;
	    		}else{
	    			speedX = 0;
	    	        speedY = -SPEED - TURBO;
	    		}
	    	}


	    	if(speedY == 0 ){

	    		if(speedX > 0){
	    			speedX = SPEED + TURBO;
	    	        speedY = 0;
	    		}else{
	    			speedX = -SPEED - TURBO;
	    	        speedY = 0;
	    		}
	    	}

	    }
	   }

}
