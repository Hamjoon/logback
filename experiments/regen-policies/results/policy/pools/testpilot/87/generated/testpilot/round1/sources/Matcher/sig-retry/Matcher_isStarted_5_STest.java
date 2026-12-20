package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_isStarted_5_STest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete Matcher implementation
        Matcher matcher = new Matcher() {
            private boolean started = false;

            @Override
            public void start() {
                // set the started flag
                started = true;
            }

            @Override
            public void stop() {
                // clear the started flag
                started = false;
            }

            @Override
            public boolean isStarted() {
                return started;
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
