package ch.qos.logback.core.boolex;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Matcher#setCaseSensitive(boolean)}.
 */
public class Matcher_setCaseSensitive_10_STest {

    /**
     * Simple concrete Matcher used only for testing the protected {@code caseSensitive}
     * field manipulation.
     */
    private static class TestMatcher extends Matcher implements LifeCycle {

        private boolean started = false;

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

        // No additional behaviour needed for this test.
    }

    @Test
    public void testSetCaseSensitive() throws Exception {
        TestMatcher matcher = new TestMatcher();

        // Access the protected field via reflection.
        Field csField = Matcher.class.getDeclaredField("caseSensitive");
        csField.setAccessible(true);

        // By default the matcher should be case‑sensitive (true).
        assertTrue("Default caseSensitive should be true", (Boolean) csField.get(matcher));

        // Switch to case‑insensitive mode.
        matcher.setCaseSensitive(false);
        assertFalse("After setCaseSensitive(false) the field should be false",
                (Boolean) csField.get(matcher));

        // Switch back to case‑sensitive mode.
        matcher.setCaseSensitive(true);
        assertTrue("After setCaseSensitive(true) the field should be true",
                (Boolean) csField.get(matcher));
    }
}
