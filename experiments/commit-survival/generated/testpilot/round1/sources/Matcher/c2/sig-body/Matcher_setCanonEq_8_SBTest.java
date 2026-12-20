package ch.qos.logback.core.boolex;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Matcher#setCanonEq(boolean)}.
 */
public class Matcher_setCanonEq_8_SBTest {

    @Test
    public void testSetCanonEq() throws Exception {
        // Create a concrete Matcher instance via an anonymous subclass.
        Matcher matcher = new Matcher() {
            @Override
            public boolean matches(String s) {
                // Simple stub implementation – not relevant for this test.
                return false;
            }

            @Override
            public void start() {
                // No‑op for this test.
            }

            @Override
            public void stop() {
                // No‑op for this test.
            }

            @Override
            public boolean isStarted() {
                return false;
            }
        };

        // Access the private 'canonEq' field via reflection.
        Field canonEqField = Matcher.class.getDeclaredField("canonEq");
        canonEqField.setAccessible(true);

        // Verify the default value (should be false as per Logback source).
        assertFalse("canonEq should be false by default", canonEqField.getBoolean(matcher));

        // Set to true and verify.
        matcher.setCanonEq(true);
        assertTrue("canonEq should be true after setCanonEq(true)", canonEqField.getBoolean(matcher));

        // Set back to false and verify again.
        matcher.setCanonEq(false);
        assertFalse("canonEq should be false after setCanonEq(false)", canonEqField.getBoolean(matcher));
    }
}
