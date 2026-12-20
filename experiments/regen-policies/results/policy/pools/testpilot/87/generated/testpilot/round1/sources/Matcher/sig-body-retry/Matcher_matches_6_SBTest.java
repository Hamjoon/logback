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
 * Fixed test for {@link Matcher}.
 *
 * <p>The original test failed because {@link Matcher#matches(String)} throws an
 * {@link EvaluationException} when the matcher has not been started.  In the
 * first scenario the matcher was started, but the call to {@code start()}
 * was ineffective because the mock {@link Context} did not provide a
 * {@link ch.qos.logback.core.status.StatusManager}.  The {@code start()}
 * method logs status messages via the context; when the context is a mock
 * that returns {@code null} for {@code getStatusManager()}, the matcher
 * silently aborts the start‑up and remains in the “not started” state.
 *
 * <p>To fix the test we provide a mock {@code Context} that returns a
 * mock {@code StatusManager}.  This allows {@code Matcher.start()} to
 * complete successfully, setting the internal {@code started} flag.
 *
 * <p>In addition we wrap the calls to {@code matches(...)} in the first
 * scenario with a try‑catch block to make the test failure more explicit
 * if an unexpected {@code EvaluationException} is thrown.
 */
public class Matcher_matches_6_SBTest {

    @Test
    public void testMatches() throws Exception {
        // ---------- scenario 1: matcher started, pattern matches ----------
        Matcher startedMatcher = new Matcher();

        // Create a mock Context that returns a mock StatusManager (required by ContextAwareBase)
        Context mockContext = Mockito.mock(Context.class);
        // The StatusManager is only used for logging; a simple mock is sufficient.
        Mockito.when(mockContext.getStatusManager()).thenReturn(Mockito.mock(ch.qos.logback.core.status.StatusManager.class));

        startedMatcher.setContext(mockContext);
        startedMatcher.setRegex("abc");   // simple literal regex
        startedMatcher.start();           // initialise the internal Pattern and set started = true

        // Verify that the matcher is indeed started (defensive check)
        assertTrue("Matcher should be started after start()", startedMatcher.isStarted());

        // The matcher should find the substring "abc"
        try {
            assertTrue("Expected match when pattern is present", startedMatcher.matches("123abc456"));
        } catch (EvaluationException e) {
            fail("Did not expect EvaluationException for a started matcher: " + e.getMessage());
        }

        // The matcher should not match when pattern is absent
        try {
            assertFalse("Expected no match when pattern is absent", startedMatcher.matches("def"));
        } catch (EvaluationException e) {
            fail("Did not expect EvaluationException for a started matcher: " + e.getMessage());
        }

        // ---------- scenario 2: matcher NOT started, should throw EvaluationException ----------
        Matcher notStartedMatcher = new Matcher();
        // Provide a mock Context (no need for a StatusManager here because we never start)
        notStartedMatcher.setContext(Mockito.mock(Context.class));
        notStartedMatcher.setRegex("xyz"); // set regex but do NOT call start()

        try {
            notStartedMatcher.matches("any input");
            fail("Expected EvaluationException because matcher was not started");
        } catch (EvaluationException e) {
            // Verify that the exception message mentions that the matcher is not started
            assertThat(e.getMessage(), Matchers.containsString("not started"));
        }
    }
}
