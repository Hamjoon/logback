package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_isCanonEq_7_STest {

    @Test
    public void testIsCanonEq() {
        // Create a minimal concrete Matcher implementation.
        Matcher matcher = new Matcher() {
            @Override
            public boolean evaluate(Object event) {
                // Not relevant for this test.
                return false;
            }
        };

        // By default the canonical‑equality flag should be false.
        assertFalse("Default isCanonEq() should be false", matcher.isCanonEq());

        // Try to set the flag via a public setter if it exists.
        try {
            Matcher.class.getMethod("setCanonEq", boolean.class)
                         .invoke(matcher, true);
        } catch (NoSuchMethodException nsme) {
            // No public setter – fall back to direct field access.
            try {
                java.lang.reflect.Field canonEqField = Matcher.class.getDeclaredField("canonEq");
                canonEqField.setAccessible(true);
                canonEqField.setBoolean(matcher, true);
            } catch (Exception e) {
                fail("Unable to set canonEq flag via reflection: " + e);
            }
        } catch (Exception e) {
            fail("Exception while invoking setCanonEq: " + e);
        }

        // After setting the flag, isCanonEq() must return true.
        assertTrue("isCanonEq() should return true after setting the flag", matcher.isCanonEq());
    }
}
