package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;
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

            @Override
            public Object[] getParameterValues(Object event) {
                // not needed for this test
                return new Object[0];
            }
        };

        // The matcher list should be non‑null and initially empty
        assertNotNull("Matcher list must not be null", evaluator.getMatcherList());
        assertTrue("Matcher list should be empty initially", evaluator.getMatcherList().isEmpty());

        // Add a mock Matcher to the list via the accessor
        Matcher mockMatcher = Mockito.mock(Matcher.class);
        evaluator.getMatcherList().add(mockMatcher);

        // Verify that the list now contains the mock and its size is 1
        assertEquals("Matcher list should contain exactly one element after addition", 1,
                evaluator.getMatcherList().size());
        assertSame("The added matcher should be present in the list", mockMatcher,
                evaluator.getMatcherList().get(0));
    }
}
