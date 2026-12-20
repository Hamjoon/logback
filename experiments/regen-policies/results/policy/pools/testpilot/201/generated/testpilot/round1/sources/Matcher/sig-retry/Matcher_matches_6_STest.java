package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Matcher_matches_6_STest {

    /**
     * Simple Matcher implementation used only for this test.
     * It returns {@code true} when the supplied input contains the substring "foo".
     * If the input is {@code null} it throws an {@link EvaluationException}.
     */
    private static class SimpleContainsFooMatcher extends ContextAwareBase implements Matcher<String> {

        @Override
        public boolean matches(String input) throws EvaluationException {
            if (input == null) {
                throw new EvaluationException("input must not be null");
            }
            return input.contains("foo");
        }
    }

    @Test
    public void testMatches() throws Exception {
        Matcher<String> matcher = new SimpleContainsFooMatcher();

        // positive case – the string contains "foo"
        assertThat("Expected matcher to return true for input containing 'foo'",
                matcher.matches("foobar"), is(true));

        // negative case – the string does not contain "foo"
        assertThat("Expected matcher to return false for input not containing 'foo'",
                matcher.matches("barbaz"), is(false));

        // exceptional case – null input should cause EvaluationException
        try {
            matcher.matches(null);
            fail("Expected EvaluationException when input is null");
        } catch (EvaluationException e) {
            assertThat(e.getMessage(), containsString("must not be null"));
        }
    }
}
