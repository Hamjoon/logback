package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_isStarted_5_STest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete Matcher implementation
        Matcher<String> matcher = new Matcher<String>() {
            @Override
            public boolean matches(String event) {
                // trivial implementation – not relevant for this test
                return true;
            }
        };

        // 1. Before start() the matcher must report not started
        assertFalse("Matcher should not be started before start() is called", matcher.isStarted());

        // 2. After start() the matcher must report started
        matcher.start();
        assertTrue("Matcher should be started after start() is called", matcher.isStarted());

        // 3. Calling start() again must keep the started state true (idempotent)
        matcher.start();
        assertTrue("Matcher should remain started after a second start()", matcher.isStarted());

        // 4. After stop() the matcher must report not started again
        matcher.stop();
        assertFalse("Matcher should not be started after stop() is called", matcher.isStarted());

        // 5. Calling stop() again must keep the not‑started state (idempotent)
        matcher.stop();
        assertFalse("Matcher should remain not started after a second stop()", matcher.isStarted());
    }
}
