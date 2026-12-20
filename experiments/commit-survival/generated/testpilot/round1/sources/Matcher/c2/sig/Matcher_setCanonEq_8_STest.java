package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Matcher_setCanonEq_8_STest {

    // Minimal concrete Matcher implementation for testing purposes.
    private static class DummyMatcher extends Matcher {
        @Override
        public boolean evaluate(Object o) {
            return false;
        }
    }

    @Test
    public void testSetCanonEq() throws Exception {
        DummyMatcher matcher = new DummyMatcher();

        // Verify the default value (should be false)
        Field canonEqField = Matcher.class.getDeclaredField("canonEq");
        canonEqField.setAccessible(true);
        assertEquals("Default canonEq should be false", false, canonEqField.getBoolean(matcher));

        // Set to true and verify
        matcher.setCanonEq(true);
        assertEquals("canonEq should be true after setCanonEq(true)", true, canonEqField.getBoolean(matcher));

        // Set back to false and verify
        matcher.setCanonEq(false);
        assertEquals("canonEq should be false after setCanonEq(false)", false, canonEqField.getBoolean(matcher));
    }
}
