package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Matcher#matches(String)}.
 */
public class Matcher_matches_6_SBDTest {

    @Test
    public void testMatches() throws Exception {
        // -------------------------------------------------
        // 1. Normal operation – matcher is started and works
        // -------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        // Stub a minimal method that Logback may call during start()
        Mockito.when(mockContext.getName()).thenReturn("testContext");

        Matcher matcher = new Matcher();
        matcher.setContext(mockContext);
        matcher.setRegex("foo.*");   // matches any string that starts with "foo"
        matcher.start();             // now the matcher should be started

        // positive case
        assertTrue("String should match the pattern", matcher.matches("foobar"));
        // negative case
        assertFalse("String should not match the pattern", matcher.matches("barfoo"));

        // -------------------------------------------------
        // 2. Error case – matcher not started
        // -------------------------------------------------
        Matcher notStarted = new Matcher();
        notStarted.setContext(mockContext);
        notStarted.setRegex("abc");
        // deliberately do NOT call start() on this matcher

        try {
            notStarted.matches("abc");
            fail("Expected EvaluationException because matcher was not started");
        } catch (EvaluationException e) {
            // Verify that the exception message mentions the matcher is not started
            assertThat(e.getMessage(), Matchers.containsString("not started"));
        }
    }
}
