package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class JaninoEventEvaluatorBase_addMatcher_5_STest {

    @Test
    public void testAddMatcher() throws Exception {
        // Create a concrete instance of the (possibly abstract) base class
        JaninoEventEvaluatorBase evaluator = new JaninoEventEvaluatorBase() {
            // no additional behaviour needed for this test
        };

        // Obtain the internal matcher list *before* adding anything
        List<?> beforeList = getMatcherList(evaluator);
        assertTrue("Matcher list should be empty before adding", beforeList.isEmpty());

        // Create a mock Matcher and add it
        @SuppressWarnings("unchecked")
        Matcher<Object> mockMatcher = (Matcher<Object>) Mockito.mock(Matcher.class);
        evaluator.addMatcher(mockMatcher);

        // Retrieve the internal matcher list again and verify the addition
        List<?> afterList = getMatcherList(evaluator);
        assertEquals("Matcher list should contain exactly one element after addMatcher", 1, afterList.size());
        assertSame("The stored matcher should be the one that was added", mockMatcher, afterList.get(0));
    }

    /**
     * Uses reflection to obtain the (presumably) private List that stores matchers
     * inside {@link JaninoEventEvaluatorBase}. The field name in the reference
     * implementation is {@code matchers}, but we also fall back to the first
     * {@code List}‑typed field we can find, to stay robust against minor
     * implementation changes.
     */
    @SuppressWarnings("unchecked")
    private List<Object> getMatcherList(JaninoEventEvaluatorBase evaluator) throws Exception {
        // First try the expected field name
        try {
            Field f = JaninoEventEvaluatorBase.class.getDeclaredField("matchers");
            f.setAccessible(true);
            Object value = f.get(evaluator);
            if (value instanceof List) {
                return (List<Object>) value;
            }
        } catch (NoSuchFieldException ignored) {
            // fall back to scanning all fields
        }

        // Scan for any List‑typed field that holds Matcher instances
        for (Field f : JaninoEventEvaluatorBase.class.getDeclaredFields()) {
            if (List.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                Object value = f.get(evaluator);
                if (value instanceof List) {
                    // Heuristic: if the list is empty or its first element is a Matcher, accept it
                    List<?> list = (List<?>) value;
                    if (list.isEmpty() || list.get(0) instanceof Matcher) {
                        return (List<Object>) list;
                    }
                }
            }
        }
        throw new IllegalStateException("Unable to locate matcher list inside JaninoEventEvaluatorBase");
    }
}
