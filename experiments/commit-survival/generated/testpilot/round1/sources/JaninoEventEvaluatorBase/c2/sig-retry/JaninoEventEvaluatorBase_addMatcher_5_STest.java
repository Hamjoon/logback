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
        // Create a concrete instance of the abstract base class.
        JaninoEventEvaluatorBase evaluator = new JaninoEventEvaluatorBase() {
            // The abstract method required by JaninoEventEvaluatorBase.
            @Override
            protected Object[] getParameterValues(Object event) {
                // For the purpose of this test the implementation is irrelevant.
                return new Object[0];
            }
        };

        // Verify that the internal matcher list is initially empty.
        List<?> beforeList = getMatcherList(evaluator);
        assertTrue("Matcher list should be empty before adding", beforeList.isEmpty());

        // Create a mock Matcher and add it to the evaluator.
        Matcher mockMatcher = Mockito.mock(Matcher.class);
        evaluator.addMatcher(mockMatcher);

        // Verify that the matcher was stored correctly.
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
        // First try the expected field name.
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

        // Scan for any List‑typed field that holds Matcher instances.
        for (Field f : JaninoEventEvaluatorBase.class.getDeclaredFields()) {
            if (List.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                Object value = f.get(evaluator);
                if (value instanceof List) {
                    List<?> list = (List<?>) value;
                    // Heuristic: accept if the list is empty or its first element is a Matcher.
                    if (list.isEmpty() || list.get(0) instanceof Matcher) {
                        return (List<Object>) list;
                    }
                }
            }
        }
        throw new IllegalStateException("Unable to locate matcher list inside JaninoEventEvaluatorBase");
    }
}
