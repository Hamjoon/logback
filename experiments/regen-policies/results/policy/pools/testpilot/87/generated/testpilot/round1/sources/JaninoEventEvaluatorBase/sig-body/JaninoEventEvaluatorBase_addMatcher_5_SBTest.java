package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link JaninoEventEvaluatorBase#addMatcher(Matcher)}.
 */
public class JaninoEventEvaluatorBase_addMatcher_5_SBTest {

    @Test
    public void testAddMatcher() throws Exception {
        // Create a concrete instance of JaninoEventEvaluatorBase.
        // The class is not abstract in the current Logback version, but if it ever becomes,
        // an anonymous subclass will still work.
        JaninoEventEvaluatorBase evaluator = new JaninoEventEvaluatorBase() {
            // No additional behaviour required for this test.
        };

        // Verify the internal matcher list is initially empty.
        Field matcherListField = JaninoEventEvaluatorBase.class.getDeclaredField("matcherList");
        matcherListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Matcher> matcherList = (List<Matcher>) matcherListField.get(evaluator);
        assertThat("matcher list should start empty", matcherList, hasSize(0));

        // Create a mock Matcher and add it.
        Matcher mockMatcher = Mockito.mock(Matcher.class);
        evaluator.addMatcher(mockMatcher);

        // Re‑fetch the list (the reference is the same, but we read it again for clarity).
        @SuppressWarnings("unchecked")
        List<Matcher> updatedMatcherList = (List<Matcher>) matcherListField.get(evaluator);

        // The list should now contain exactly the mock matcher we added.
        assertThat("matcher list should contain one element after addMatcher", updatedMatcherList, hasSize(1));
        assertThat("matcher list should contain the added matcher", updatedMatcherList, contains(mockMatcher));
    }
}
