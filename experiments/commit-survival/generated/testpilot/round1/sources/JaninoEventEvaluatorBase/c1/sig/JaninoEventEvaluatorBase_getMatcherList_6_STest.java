package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link JaninoEventEvaluatorBase#getMatcherList()}.
 */
public class JaninoEventEvaluatorBase_getMatcherList_6_STest {

    @Test
    public void testGetMatcherList() {
        // Create a concrete instance of the abstract JaninoEventEvaluatorBase
        JaninoEventEvaluatorBase evaluator = new JaninoEventEvaluatorBase() {
            @Override
            public boolean evaluate(Object event) {
                // trivial implementation – not used in this test
                return false;
            }
        };

        // The matcher list should be non‑null and initially empty
        assertNotNull("Matcher list must not be null", evaluator.getMatcherList());
        assertThat("Matcher list should be empty initially", evaluator.getMatcherList(), is(empty()));

        // Add a mock Matcher to the list via the accessor
        Matcher mockMatcher = Mockito.mock(Matcher.class);
        evaluator.getMatcherList().add(mockMatcher);

        // Verify that the list now contains the mock and its size is 1
        assertThat("Matcher list should contain exactly one element after addition",
                evaluator.getMatcherList(), hasSize(1));
        assertThat("The added matcher should be present in the list",
                evaluator.getMatcherList(), contains(mockMatcher));
    }
}
