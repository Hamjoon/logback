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

    /**
     * Verifies that {@code setCanonEq} correctly updates the internal {@code canonEq}
     * flag of a {@link Matcher}. The test creates a minimal concrete subclass of
     * {@link Matcher}, invokes the setter with both {@code true} and {@code false},
     * and inspects the private field via reflection.
     */
    @Test
    public void testSetCanonEq() throws Exception {
        // Create a minimal concrete Matcher implementation.
        Matcher matcher = new Matcher() {
            @Override
            public void start() { /* no‑op */ }

            @Override
            public void stop() { /* no‑op */ }

            @Override
            public boolean isStarted() { return true; }

            @Override
            public boolean matches(String s) { return false; }
        };

        // Access the private 'canonEq' field.
        Field canonEqField = Matcher.class.getDeclaredField("canonEq");
        canonEqField.setAccessible(true);

        // Default value should be false (as defined in Matcher).
        assertFalse("canonEq should be false by default", (boolean) canonEqField.get(matcher));

        // Set to true and verify.
        matcher.setCanonEq(true);
        assertTrue("canonEq should be true after setCanonEq(true)", (boolean) canonEqField.get(matcher));

        // Set back to false and verify.
        matcher.setCanonEq(false);
        assertFalse("canonEq should be false after setCanonEq(false)", (boolean) canonEqField.get(matcher));
    }
}
