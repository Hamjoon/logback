package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Matcher#getName()}.
 */
public class Matcher_getName_13_SBTest {

    /**
     * Simple concrete implementation of {@link Matcher} required for testing.
     */
    private static class SimpleMatcher extends Matcher {
        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        @Override
        public boolean isStarted() {
            return false;
        }
    }

    @Test
    public void testGetName() {
        SimpleMatcher matcher = new SimpleMatcher();

        // By default the name should be null
        assertNull("Default name should be null", matcher.getName());

        // Set a name and verify that getName returns the same value
        String expectedName = "myTestMatcher";
        matcher.setName(expectedName);
        assertEquals("getName should return the name that was set", expectedName, matcher.getName());

        // Additionally verify using Hamcrest for completeness
        assertThat("Hamcrest check for name", matcher.getName(), Matchers.is(expectedName));
    }
}
