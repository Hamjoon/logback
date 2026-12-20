package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Matcher#setCanonEq(boolean)}.
 */
public class Matcher_setCanonEq_8_STest {

    @Test
    public void testSetCanonEq() throws Exception {
        // Create a minimal concrete Matcher instance.
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean matches(Object event) {
                // Irrelevant for this test.
                return false;
            }

            @Override
            public void start() {
                // No‑op.
            }

            @Override
            public void stop() {
                // No‑op.
            }

            @Override
            public boolean isStarted() {
                // Pretend it is always started.
                return true;
            }
        };

        // Verify that setting canonEq to true really changes the internal flag.
        matcher.setCanonEq(true);
        Field canonEqField = Matcher.class.getDeclaredField("canonEq");
        canonEqField.setAccessible(true);
        assertTrue("canonEq should be true after setCanonEq(true)", (Boolean) canonEqField.get(matcher));

        // Verify that setting canonEq to false resets the flag.
        matcher.setCanonEq(false);
        assertFalse("canonEq should be false after setCanonEq(false)", (Boolean) canonEqField.get(matcher));
    }
}
