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
            public boolean evaluate(Object event) {
                // Irrelevant for this test
                return false;
            }
        };

        // By default, canonEq should be false
        assertFalse("Default canonEq should be false", matcher.isCanonEq());

        // Set canonEq to true and verify
        matcher.setCanonEq(true);
        assertTrue("canonEq should be true after setCanonEq(true)", matcher.isCanonEq());

        // Set canonEq back to false and verify again
        matcher.setCanonEq(false);
        assertFalse("canonEq should be false after setCanonEq(false)", matcher.isCanonEq());
    }
}
