package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class JaninoEventEvaluatorBase_addMatcher_5_STest {

    /**
     * Verify that {@code JaninoEventEvaluatorBase#addMatcher(Matcher)} actually stores the
     * matcher in the internal matcher collection.
     *
     * <p>The concrete {@code JaninoEventEvaluatorBase} class is abstract, therefore we
     * instantiate an anonymous subclass that provides dummy implementations of the
     * abstract {@code evaluate} and {@code getParameterValues} methods. The test then uses
     * reflection to inspect the private {@code matcherList} field (the field name used by
     * Logback's source code) and asserts that the list size grows after the call to
     * {@code addMatcher} and that the stored element is exactly the matcher we supplied.</p>
     */
    @Test
    public void testAddMatcher() throws Exception {
        // Create a concrete instance of the abstract base class.
        JaninoEventEvaluatorBase evaluator = new JaninoEventEvaluatorBase() {
            @Override
            public boolean evaluate(Object event) {
                // Dummy implementation – not used in this test.
                return false;
            }

            @Override
            public Map<String, Object> getParameterValues(Object event) {
                // Dummy implementation – not used in this test.
                return Collections.emptyMap();
            }
        };

        // Obtain the private List<Matcher> field that holds the matchers.
        Field matcherListField = JaninoEventEvaluatorBase.class.getDeclaredField("matcherList");
        matcherListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Matcher> matcherList = (List<Matcher>) matcherListField.get(evaluator);

        // The list should be empty initially.
        assertTrue("Matcher list should be empty before adding", matcherList.isEmpty());

        // Create a mock Matcher and add it.
        Matcher mockMatcher = Mockito.mock(Matcher.class);
        evaluator.addMatcher(mockMatcher);

        // After adding, the list must contain exactly one element – the mock we added.
        assertEquals("Matcher list should contain one element after addMatcher", 1, matcherList.size());
        assertSame("The stored matcher should be the same instance that was added",
                mockMatcher, matcherList.get(0));
    }
}
