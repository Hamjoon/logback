package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventInterpreter_getEventPlayer_1_STest {

    @Test
    public void testGetEventPlayer() {
        // Create a fresh interpreter instance
        SaxEventInterpreter interpreter = new SaxEventInterpreter();

        // Retrieve the EventPlayer twice
        Object player1 = interpreter.getEventPlayer();
        Object player2 = interpreter.getEventPlayer();

        // Basic sanity checks
        assertNotNull("First EventPlayer should not be null", player1);
        assertNotNull("Second EventPlayer should not be null", player2);

        // Verify that the returned object is the expected inner class
        String className = player1.getClass().getName();
        assertTrue("Returned object should be an EventPlayer implementation",
                className.endsWith("SaxEventInterpreter$EventPlayer"));

        // Ensure that each call returns a distinct instance (as per Logback's implementation)
        assertNotSame("Two calls to getEventPlayer() should return different instances", player1, player2);
    }
}
