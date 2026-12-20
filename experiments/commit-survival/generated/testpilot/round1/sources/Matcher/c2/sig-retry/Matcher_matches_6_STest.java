package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Matcher_matches_6_STest {

    @Test
    public void testMatches() throws Exception {
        // Create a concrete instance of the abstract Matcher class
        Matcher matcher = new Matcher() {
            // No additional behaviour needed for this test
        };

        // Mock the EventEvaluator that Matcher delegates to
        EventEvaluator<String> evaluatorMock = Mockito.mock(EventEvaluator.class);
        Mockito.when(evaluatorMock.evaluate(Mockito.anyString()))
                .thenReturn(true)                                 // first call → true
                .thenReturn(false)                                // second call → false
                .thenThrow(new EvaluationException("boom"));   // third call → exception

        // Inject the mock evaluator into the Matcher via reflection
        Field evaluatorField = Matcher.class.getDeclaredField("evaluator");
        evaluatorField.setAccessible(true);
        evaluatorField.set(matcher, evaluatorMock);

        // 1️⃣ matches should return true on the first invocation
        assertTrue("First call should return true", matcher.matches("any input"));

        // 2️⃣ matches should return false on the second invocation
        assertFalse("Second call should return false", matcher.matches("any input"));

        // 3️⃣ matches should propagate EvaluationException on the third invocation
        try {
            matcher.matches("any input");
            fail("Expected EvaluationException to be thrown");
        } catch (EvaluationException e) {
            assertThat(e.getMessage(), containsString("boom"));
        }
    }
}
