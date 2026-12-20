package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_start_3_STest {

    @Test
    public void testStart() {
        // Create a minimal concrete Matcher implementation
        Matcher<Object> matcher = new Matcher<Object>() {
            private boolean started = false;

            @Override
            public boolean evaluate(Object event) {
                // Simple stub implementation – not relevant for start()
                return false;
            }

            @Override
            public void start() {
                started = true;
            }

            @Override
            public void stop() {
                started = false;
            }

            @Override
            public boolean isStarted() {
                return started;
            }
        };

        // Initially the matcher must not be started
        assertFalse("Matcher should not be started before start() is called", matcher.isStarted());

        // Invoke start() and verify the state changes to started
        matcher.start();
        assertTrue("Matcher should be started after start() is called", matcher.isStarted());

        // Calling start() a second time must leave the matcher in the started state
        matcher.start();
        assertTrue("Matcher should remain started after a second start() call", matcher.isStarted());
    }
}
