package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Matcher_matches_6_SBTest {

    @Test
    public void testMatches() throws EvaluationException {
        // ----------- happy path: matcher started and regex matches ----------
        Matcher matcher = new Matcher();
        matcher.setRegex("foo");          // simple regex that matches the substring "foo"
        matcher.start();                  // initialise the internal Pattern

        // should find "foo" inside the input string
        assertTrue("Expected matcher to find 'foo' in 'foobar'", matcher.matches("foobar"));
        // should not find "foo" in a string that does not contain it
        assertFalse("Expected matcher not to find 'foo' in 'barbaz'", matcher.matches("barbaz"));

        // ----------- error path: matcher not started -------------------------
        Matcher notStarted = new Matcher();
        notStarted.setRegex("any");       // set a regex but do NOT call start()

        try {
            notStarted.matches("any");
            fail("Expected EvaluationException because matcher was not started");
        } catch (EvaluationException e) {
            // verify that the exception message mentions the matcher is not started
            assertThat(e.getMessage(), Matchers.containsString("not started"));
        }
    }
}
