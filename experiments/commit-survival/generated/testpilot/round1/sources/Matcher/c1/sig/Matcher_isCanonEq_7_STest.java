package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link Matcher#isCanonEq()}.
 */
public class Matcher_isCanonEq_7_STest {

    @Test
    public void testIsCanonEq() {
        // Create a minimal concrete Matcher implementation.
        Matcher matcher = new Matcher() {
            @Override
            public boolean evaluate(Object event) {
                // No real evaluation needed for this test.
                return false;
            }
        };

        // By default the canonical‑equality flag should be false.
        assertThat("Default canonEq should be false", matcher.isCanonEq(), is(false));

        // Enable canonical equality and verify.
        matcher.setCanonEq(true);
        assertThat("After setting to true, canonEq should be true", matcher.isCanonEq(), is(true));

        // Disable it again and verify.
        matcher.setCanonEq(false);
        assertThat("After resetting to false, canonEq should be false", matcher.isCanonEq(), is(false));
    }
}
