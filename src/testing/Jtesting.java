package testing;

import static org.junit.Assert.*;

import org.junit.Test;

import controller.MoveDirection;
import controller.PlayerControl;

/**
 * Testing with junit
 *
 * @author Diego
 *
 */


public class Jtesting {

	private PlayerControl controller;

	//controller.getMoveDirection();


	  @Test
	  public void testDown() {
		controller.down();
		String expected = "DOWN";
		//assertEquals(expected, controller.down() );
	  }




}
