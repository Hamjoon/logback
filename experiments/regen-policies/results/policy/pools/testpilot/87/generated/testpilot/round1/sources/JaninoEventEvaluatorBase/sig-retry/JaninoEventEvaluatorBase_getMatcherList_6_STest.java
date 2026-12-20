package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.List;

/**
 * Tests for {@link JaninoEventEvaluatorBase#getMatcherList()}.
 */
public class JaninoEventEvaluatorBase_getMatcherList_6_STest {

    @Test
    public void testGetMatcherList() {
        // Create a concrete instance of the abstract class.
        JaninoEventEvaluatorBase evaluator = new JaninoEventEvaluatorBase() {
            @Override
            public boolean evaluate(Object event) {
                // Dummy implementation – not relevant for this test.
                return false;
            }

            @Override
            public Object[] getParameterValues(Object event) {
                // Dummy implementation – not relevant for this test.
                return new Object[0];
            }
        };

        // 1. The matcher list should be initially empty.
        List<Matcher> initialList = evaluator.getMatcherList();
        assertNotNull("Matcher list must not be null", initialList);
        assertTrue("Matcher list should be empty initially", initialList.isEmpty());

        // 2. Add a mock Matcher to the list and verify that the same list is returned.
        Matcher mockMatcher = Mockito.mock(Matcher.class);
        initialList.add(mockMatcher);

        List<Matcher> afterAddList = evaluator.getMatcherList();
        assertEquals("Matcher list size should be 1 after adding a matcher", 1, afterAddList.size());
        assertSame("The matcher returned should be the same instance that was added",
                mockMatcher, afterAddList.get(0));

        // 3. Ensure that the list reference is the same (i.e., getMatcherList does not create a copy).
        assertSame("getMatcherList should return the same list instance each time",
                initialList, afterAddList);
    }
}
