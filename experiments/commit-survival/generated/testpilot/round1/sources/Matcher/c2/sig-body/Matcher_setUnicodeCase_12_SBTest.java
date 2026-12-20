package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Matcher#setUnicodeCase(boolean)}.
 */
public class Matcher_setUnicodeCase_12_SBTest {

    @Test
    public void testSetUnicodeCase() {
        // Create a minimal concrete Matcher instance.
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean matches(Object event) {
                // No real matching logic needed for this test.
                return false;
            }
        };

        // Verify the default value (should be false).
        assertThat("Unicode case should be disabled by default",
                matcher.isUnicodeCase(), Matchers.is(false));

        // Enable Unicode case and verify.
        matcher.setUnicodeCase(true);
        assertThat("Unicode case should be enabled after setUnicodeCase(true)",
                matcher.isUnicodeCase(), Matchers.is(true));

        // Disable Unicode case again and verify.
        matcher.setUnicodeCase(false);
        assertThat("Unicode case should be disabled after setUnicodeCase(false)",
                matcher.isUnicodeCase(), Matchers.is(false));
    }
}
