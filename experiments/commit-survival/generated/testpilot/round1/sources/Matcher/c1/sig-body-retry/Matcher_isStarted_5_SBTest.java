package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Matcher#isStarted()}.
 */
public class Matcher_isStarted_5_SBTest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete Matcher implementation using a raw type,
        // because the Matcher class in this version of Logback is not generic.
        Matcher matcher = new Matcher() {
            @Override
            public boolean evaluate(Object event) {
                // Simple stub implementation – not relevant for the start/stop test.
                return false;
            }
        };

        // Initially the matcher should not be started.
        assertThat("Matcher should be stopped initially", matcher.isStarted(), Matchers.is(false));

        // After calling start(), isStarted() must return true.
        matcher.start();
        assertThat("Matcher should be started after start()", matcher.isStarted(), Matchers.is(true));

        // After calling stop(), isStarted() must return false again.
        matcher.stop();
        assertThat("Matcher should be stopped after stop()", matcher.isStarted(), Matchers.is(false));
    }
}
