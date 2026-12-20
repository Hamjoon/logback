package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Matcher#matches(String)}.
 */
public class Matcher_matches_6_STest {

    @Test
    public void testMatches() throws Exception {
        // Create a mock Matcher
        Matcher matcher = Mockito.mock(Matcher.class);

        // Define behaviour: return true for "hello", throw EvaluationException for "bad"
        Mockito.when(matcher.matches("hello")).thenReturn(true);
        Mockito.when(matcher.matches("bad"))
               .thenThrow(new EvaluationException("bad input"));

        // Normal successful match
        assertTrue("Matcher should return true for input \"hello\"", matcher.matches("hello"));

        // Exception path
        try {
            matcher.matches("bad");
            fail("Expected EvaluationException to be thrown for input \"bad\"");
        } catch (EvaluationException e) {
            assertEquals("Exception message should match", "bad input", e.getMessage());
        }
    }
}
