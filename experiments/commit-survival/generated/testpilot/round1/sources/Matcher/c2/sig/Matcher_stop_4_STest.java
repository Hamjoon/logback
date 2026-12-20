package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_stop_4_STest {

    @Test
    public void testStop() {
        // Create a minimal concrete Matcher implementation
        Matcher<String> matcher = new Matcher<String>() {
            @Override
            public boolean matches(String event) {
                // Dummy implementation – not used in this test
                return false;
            }
        };

        // Ensure the matcher is started first so that stop() has a state to change
        matcher.start();
        assertTrue("Matcher should be started after start()", matcher.isStarted());

        // Invoke stop() and verify the state changes to not‑started
        matcher.stop();
        assertFalse("Matcher should not be started after stop()", matcher.isStarted());

        // Calling stop() again must be safe and leave the matcher not started
        matcher.stop();
        assertFalse("Matcher should remain not started after a second stop()", matcher.isStarted());
    }
}
