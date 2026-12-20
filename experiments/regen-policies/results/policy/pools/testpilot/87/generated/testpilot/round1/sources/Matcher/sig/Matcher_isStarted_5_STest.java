package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_isStarted_5_STest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete Matcher implementation
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public void start() {
                // Delegate to the default implementation which sets the started flag
                super.start();
            }

            @Override
            public void stop() {
                // Delegate to the default implementation which clears the started flag
                super.stop();
            }

            @Override
            public boolean matches(Object event) {
                // Irrelevant for this test
                return false;
            }
        };

        // Before start, isStarted() should be false
        assertFalse("Matcher should not be started initially", matcher.isStarted());

        // After start, isStarted() should be true
        matcher.start();
        assertTrue("Matcher should be started after start()", matcher.isStarted());

        // After stop, isStarted() should be false again
        matcher.stop();
        assertFalse("Matcher should not be started after stop()", matcher.isStarted());
    }
}
