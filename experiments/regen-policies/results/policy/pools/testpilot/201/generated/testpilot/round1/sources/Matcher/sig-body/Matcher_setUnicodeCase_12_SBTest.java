package ch.qos.logback.core.boolex;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link Matcher#setUnicodeCase(boolean)}.
 */
public class Matcher_setUnicodeCase_12_SBTest {

    /**
     * A minimal concrete implementation of {@link Matcher} so that we can
     * instantiate it and exercise the {@code setUnicodeCase} method.
     */
    private static class DummyMatcher extends Matcher {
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

        @Override
        public String getName() {
            return "dummy";
        }
    }

    @Test
    public void testSetUnicodeCase() throws Exception {
        DummyMatcher matcher = new DummyMatcher();

        // Use reflection to obtain the private field that stores the flag.
        Field unicodeCaseField = Matcher.class.getDeclaredField("unicodeCase");
        unicodeCaseField.setAccessible(true);

        // The default value should be false (as defined in Matcher).
        assertFalse("unicodeCase should be false by default",
                (Boolean) unicodeCaseField.get(matcher));

        // Set to true and verify.
        matcher.setUnicodeCase(true);
        assertTrue("unicodeCase should be true after setUnicodeCase(true)",
                (Boolean) unicodeCaseField.get(matcher));

        // Set back to false and verify again.
        matcher.setUnicodeCase(false);
        assertFalse("unicodeCase should be false after setUnicodeCase(false)",
                (Boolean) unicodeCaseField.get(matcher));
    }
}
