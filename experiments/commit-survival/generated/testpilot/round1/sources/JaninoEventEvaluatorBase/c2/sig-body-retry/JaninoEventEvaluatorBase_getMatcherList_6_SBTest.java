package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.Map;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link JaninoEventEvaluatorBase#getMatcherList()}.
 */
public class JaninoEventEvaluatorBase_getMatcherList_6_SBTest {

    @Test
    public void testGetMatcherList() {
        // Create a concrete instance of the abstract JaninoEventEvaluatorBase
        JaninoEventEvaluatorBase<Object> evaluator = new JaninoEventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // simple stub implementation – not relevant for this test
                return false;
            }

            @Override
            public Map<String, Object> getParameterValues(Object event) {
                // stub implementation – not relevant for this test
                return null;
            }
        };

        // The matcher list should be non‑null and initially empty
        List<Matcher> matcherList = evaluator.getMatcherList();
        assertNotNull("Matcher list must not be null", matcherList);
        assertThat("Matcher list should be empty initially", matcherList, is(empty()));

        // Add a mock Matcher to the list via the getter and verify the change
        Matcher mockMatcher = Mockito.mock(Matcher.class);
        matcherList.add(mockMatcher);

        // Retrieve the list again and assert it contains the mock
        List<Matcher> retrievedAgain = evaluator.getMatcherList();
        assertThat("Matcher list should contain the added mock", retrievedAgain, hasItem(mockMatcher));
        assertEquals("Matcher list size should be 1 after addition", 1, retrievedAgain.size());
    }
}
