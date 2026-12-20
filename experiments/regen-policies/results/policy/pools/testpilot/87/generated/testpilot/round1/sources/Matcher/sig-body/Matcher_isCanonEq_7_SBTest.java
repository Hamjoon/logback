package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_isCanonEq_7_SBTest {

    @Test
    public void testIsCanonEq() {
        // Create a minimal concrete Matcher instance (Matcher is abstract)
        Matcher matcher = new Matcher() {
            @Override
            public boolean matches(String s) {
                // Irrelevant for this test
                return false;
            }
        };

        // By default the canonical‑equality flag should be false
        assertFalse("Default canonEq should be false", matcher.isCanonEq());

        // Enable canonical equality and verify the getter reflects the change
        matcher.setCanonEq(true);
        assertTrue("canonEq should be true after setCanonEq(true)", matcher.isCanonEq());

        // Disable it again and verify
        matcher.setCanonEq(false);
        assertFalse("canonEq should be false after setCanonEq(false)", matcher.isCanonEq());
    }
}
