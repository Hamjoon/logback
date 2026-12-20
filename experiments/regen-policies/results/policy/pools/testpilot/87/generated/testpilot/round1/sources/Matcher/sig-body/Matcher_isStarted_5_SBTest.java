package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Matcher#isStarted()}.
 */
public class Matcher_isStarted_5_SBTest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete Matcher implementation.
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean matches(Object event) {
                // No real matching logic needed for this test.
                return false;
            }
        };

        // Initially the matcher must not be started.
        assertThat("Matcher should be not started before start()", matcher.isStarted(), is(false));

        // After invoking start(), isStarted() must return true.
        matcher.start();
        assertThat("Matcher should be started after start()", matcher.isStarted(), is(true));

        // After invoking stop(), isStarted() must return false again.
        matcher.stop();
        assertThat("Matcher should be not started after stop()", matcher.isStarted(), is(false));
    }
}
