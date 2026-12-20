package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_start_3_STest {

    /**
     * Verify that {@link Matcher#start()} correctly transitions the matcher
     * to the started state and that the operation is idempotent.
     */
    @Test
    public void testStart() {
        // Create a minimal concrete Matcher implementation for String values.
        Matcher<String> matcher = new Matcher<String>() {
            @Override
            public boolean evaluate(String event) {
                // Simple stub – the actual evaluation logic is irrelevant for this test.
                return false;
            }
        };

        // Configure a regular expression – this is the typical usage pattern.
        matcher.setRegex("foo.*");

        // Before start() the matcher must report that it is not started.
        assertFalse("Matcher should not be started before start() is invoked", matcher.isStarted());

        // Invoke start() – this should compile the regex and set the started flag.
        matcher.start();

        // After start() the matcher must report that it is started.
        assertTrue("Matcher should be started after start() is invoked", matcher.isStarted());

        // Calling start() a second time must not change the state (idempotent).
        matcher.start();
        assertTrue("Matcher should remain started after a second start() call", matcher.isStarted());
    }
}
