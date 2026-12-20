package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_isCanonEq_7_STest {

    @Test
    public void testIsCanonEq() {
        // Create a minimal concrete Matcher implementation using the generic type.
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean matches(Object event) {
                // Stub implementation – not relevant for this test.
                return false;
            }
        };

        // Case 1: pattern starts with "==" → canonEq should be true.
        matcher.setPattern("==canonicalPattern");
        assertTrue("Pattern beginning with \"==\" must set canonEq to true",
                matcher.isCanonEq());

        // Case 2: pattern does NOT start with "==" → canonEq should be false.
        matcher.setPattern("nonCanonicalPattern");
        assertFalse("Pattern not beginning with \"==\" must set canonEq to false",
                matcher.isCanonEq());
    }
}
