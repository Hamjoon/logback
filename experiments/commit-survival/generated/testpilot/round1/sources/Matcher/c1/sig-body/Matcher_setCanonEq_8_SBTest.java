package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Matcher#setCanonEq(boolean)}.
 */
public class Matcher_setCanonEq_8_SBTest {

    @Test
    public void testSetCanonEq() throws Exception {
        // Create a minimal concrete Matcher instance.
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean getResult(Object event) {
                // The actual matching logic is irrelevant for this test.
                return false;
            }
        };

        // Verify default value (should be false as per Logback source).
        Field canonEqField = Matcher.class.getDeclaredField("canonEq");
        canonEqField.setAccessible(true);
        assertFalse("canonEq should be false by default", (boolean) canonEqField.get(matcher));

        // Set to true and verify.
        matcher.setCanonEq(true);
        assertTrue("canonEq should be true after setCanonEq(true)", (boolean) canonEqField.get(matcher));

        // Set back to false and verify.
        matcher.setCanonEq(false);
        assertFalse("canonEq should be false after setCanonEq(false)", (boolean) canonEqField.get(matcher));
    }
}
