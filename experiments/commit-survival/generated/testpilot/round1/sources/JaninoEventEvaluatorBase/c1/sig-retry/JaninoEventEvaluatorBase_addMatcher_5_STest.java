package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link JaninoEventEvaluatorBase#addMatcher(Matcher)}.
 */
public class JaninoEventEvaluatorBase_addMatcher_5_STest {

    @Test
    public void testAddMatcher() throws Exception {
        // Create a concrete instance of the abstract JaninoEventEvaluatorBase.
        JaninoEventEvaluatorBase evaluator = new JaninoEventEvaluatorBase() {
            @Override
            public boolean evaluate(Object event) {
                // Simple stub implementation – the actual evaluation logic is irrelevant for this test.
                return false;
            }
        };

        // Create a mock Matcher.
        Matcher mockMatcher = Mockito.mock(Matcher.class);

        // Use reflection to obtain the internal matcher collection.
        // The field name in the current Logback implementation is "matcherList".
        // If the name changes in the future, the test will still try "matchers" as a fallback.
        Field matcherField;
        try {
            matcherField = JaninoEventEvaluatorBase.class.getDeclaredField("matcherList");
        } catch (NoSuchFieldException e) {
            matcherField = JaninoEventEvaluatorBase.class.getDeclaredField("matchers");
        }
        matcherField.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<Matcher> matcherList = (List<Matcher>) matcherField.get(evaluator);

        // Verify the list is initially empty.
        assertTrue("Matcher list should be empty before adding", matcherList.isEmpty());

        // Add the matcher using the method under test.
        evaluator.addMatcher(mockMatcher);

        // Verify that the matcher was added.
        assertThat("Matcher list should contain the added matcher",
                matcherList, Matchers.contains(mockMatcher));

        // Adding the same matcher again should increase the size (no deduplication logic).
        evaluator.addMatcher(mockMatcher);
        assertEquals("Matcher list size should be 2 after adding the same matcher twice",
                2, matcherList.size());
    }
}
