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
        };

        // 1. Verify that the matcher list is initially non‑null and empty
        List<Matcher> initialList = evaluator.getMatcherList();
        assertNotNull("Matcher list should never be null", initialList);
        assertThat("Initial matcher list should be empty", initialList, is(empty()));

        // 2. Create a mock Matcher and set a new list containing it
        Matcher mockMatcher = Mockito.mock(Matcher.class);
        List<Matcher> newList = new ArrayList<>();
        newList.add(mockMatcher);
        evaluator.setMatcherList(newList);   // public setter defined in the base class

        // 3. Retrieve the list again and verify its contents
        List<Matcher> retrieved = evaluator.getMatcherList();
        assertThat("Matcher list should contain exactly one element after setting", retrieved, hasSize(1));
        assertSame("The element in the list should be the mock matcher we added", mockMatcher, retrieved.get(0));
    }
}
