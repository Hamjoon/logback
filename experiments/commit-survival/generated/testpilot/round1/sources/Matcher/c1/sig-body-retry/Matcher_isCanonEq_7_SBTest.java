package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_isCanonEq_7_SBTest {

    @Test
    public void testIsCanonEq() {
        // Create a minimal concrete Matcher implementation with the proper generic type
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean matches(Object event) {
                // Irrelevant for this test
                return false;
            }
        };

        // By default the canonical‑equality flag should be false
        assertFalse("Default canonEq should be false", matcher.isCanonEq());

        // Turn the flag on and verify
        matcher.setCanonEq(true);
        assertTrue("canonEq should be true after setCanonEq(true)", matcher.isCanonEq());

        // Turn the flag off again and verify
        matcher.setCanonEq(false);
        assertFalse("canonEq should be false after setCanonEq(false)", matcher.isCanonEq());
    }
}
