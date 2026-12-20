package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link JaninoEventEvaluatorBase#addMatcher(Matcher)}.
 */
public class JaninoEventEvaluatorBase_addMatcher_5_SBTest {

    @Test
    public void testAddMatcher() throws Exception {
        // Create a concrete instance of the (abstract) JaninoEventEvaluatorBase
        JaninoEventEvaluatorBase evaluator = new JaninoEventEvaluatorBase() {
            @Override
            protected Map<String, Object> getParameterValues(Object event) {
                // For the purpose of this test the actual implementation is irrelevant.
                return Collections.emptyMap();
            }
        };

        // Mock a Matcher instance
        Matcher mockMatcher = Mockito.mock(Matcher.class);

        // Invoke the method under test
        evaluator.addMatcher(mockMatcher);

        // Use reflection to access the internal matcher list
        Field matcherListField = JaninoEventEvaluatorBase.class.getDeclaredField("matcherList");
        matcherListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Matcher> matcherList = (List<Matcher>) matcherListField.get(evaluator);

        // Verify that the matcher was added
        assertThat("Matcher list should contain exactly one element after addMatcher",
                matcherList, Matchers.hasSize(1));
        assertSame("The matcher stored in the list should be the same instance that was added",
                mockMatcher, matcherList.get(0));
    }
}
