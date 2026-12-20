package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_isCanonEq_7_SBTest {

    @Test
    public void testIsCanonEq() {
        // Create a fresh Matcher instance
        Matcher matcher = new Matcher();

        // By default the canonical‑equality flag should be false
        assertFalse("Default canonEq should be false", matcher.isCanonEq());

        // Set the flag to true and verify
        matcher.setCanonEq(true);
        assertTrue("canonEq should be true after setting to true", matcher.isCanonEq());

        // Reset the flag to false and verify again
        matcher.setCanonEq(false);
        assertFalse("canonEq should be false after setting to false", matcher.isCanonEq());
    }
}
