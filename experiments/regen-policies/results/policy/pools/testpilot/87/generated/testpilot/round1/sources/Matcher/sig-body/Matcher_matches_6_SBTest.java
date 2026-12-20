package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Matcher_matches_6_SBTest {

    @Test
    public void testMatches() throws Exception {
        // ---------- scenario 1: matcher started, pattern matches ----------
        Matcher startedMatcher = new Matcher();
        // provide a mock Context (Matcher extends ContextAwareBase which needs a Context)
        Context mockContext = Mockito.mock(Context.class);
        startedMatcher.setContext(mockContext);
        startedMatcher.setRegex("abc");   // simple literal regex
        startedMatcher.start();           // initialise the internal Pattern and set started = true

        // should find the substring "abc"
        assertTrue("Expected match when pattern is present", startedMatcher.matches("123abc456"));
        // should not match when pattern is absent
        assertFalse("Expected no match when pattern is absent", startedMatcher.matches("def"));

        // ---------- scenario 2: matcher NOT started, should throw EvaluationException ----------
        Matcher notStartedMatcher = new Matcher();
        notStartedMatcher.setContext(Mockito.mock(Context.class));
        notStartedMatcher.setRegex("xyz"); // set regex but do NOT call start()

        try {
            notStartedMatcher.matches("any input");
            fail("Expected EvaluationException because matcher was not started");
        } catch (EvaluationException e) {
            // verify that the exception message mentions the matcher is not started
            assertThat(e.getMessage(), Matchers.containsString("not started"));
        }
    }
}
