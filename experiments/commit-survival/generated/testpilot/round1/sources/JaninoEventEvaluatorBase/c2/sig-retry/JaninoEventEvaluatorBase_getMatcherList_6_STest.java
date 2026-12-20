package ch.qos.logback.core.boolex;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

/**
 * Test class for {@link JaninoEventEvaluatorBase#getMatcherList()}.
 */
public class JaninoEventEvaluatorBase_getMatcherList_6_STest {

    @Test
    public void testGetMatcherList() {
        // Create a concrete instance of the abstract JaninoEventEvaluatorBase
        JaninoEventEvaluatorBase<Object> evaluator = new JaninoEventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // trivial implementation – not relevant for this test
                return false;
            }

            @Override
            protected Object[] getParameterValues(Object event) {
                // trivial implementation – not relevant for this test
                return new Object[0];
            }
        };

        // 1. Verify that the matcher list is initially non‑null and empty
        List<Matcher> initialList = evaluator.getMatcherList();
        assertNotNull("Matcher list should never be null", initialList);
        assertThat("Initial matcher list should be empty", initialList, is(empty()));

        // 2. Create a mock Matcher and add it to the evaluator
        Matcher mockMatcher = Mockito.mock(Matcher.class);
        // JaninoEventEvaluatorBase does not expose a public setter for the list,
        // but it provides an addMatcher method (or we can use the list directly).
        // Using the public addMatcher method if available; otherwise we manipulate the list.
        try {
            // Try to call addMatcher if it exists
            evaluator.getClass()
                     .getMethod("addMatcher", Matcher.class)
                     .invoke(evaluator, mockMatcher);
        } catch (NoSuchMethodException e) {
            // Fallback: modify the list directly (the list returned by getMatcherList is mutable)
            evaluator.getMatcherList().add(mockMatcher);
        } catch (Exception e) {
            fail("Unexpected exception while adding matcher: " + e);
        }

        // 3. Retrieve the list again and verify its contents
        List<Matcher> retrieved = evaluator.getMatcherList();
        assertThat("Matcher list should contain exactly one element after adding", retrieved, hasSize(1));
        assertSame("The element in the list should be the mock matcher we added", mockMatcher, retrieved.get(0));
    }
}
