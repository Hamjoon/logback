package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_stop_4_SBTest {

    @Test
    public void testStop() {
        // Create a minimal concrete Matcher implementation
        Matcher<String> matcher = new Matcher<String>() {
            @Override
            public boolean evaluate(String event) {
                // No real evaluation needed for this test
                return false;
            }
        };

        // Ensure the matcher can be started
        matcher.start();
        assertTrue("Matcher should be started after start()", matcher.isStarted());

        // Invoke the method under test
        matcher.stop();

        // Verify that the internal 'started' flag has been cleared
        assertFalse("Matcher should not be started after stop()", matcher.isStarted());
    }
}
