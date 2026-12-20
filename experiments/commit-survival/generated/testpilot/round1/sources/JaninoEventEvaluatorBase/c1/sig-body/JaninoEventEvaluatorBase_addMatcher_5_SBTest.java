package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link JaninoEventEvaluatorBase#addMatcher(org.ch.qos.logback.core.boolex.Matcher)}.
 */
public class JaninoEventEvaluatorBase_addMatcher_5_SBTest {

    @Test
    public void testAddMatcher() throws Exception {
        // Arrange: create a concrete instance of the abstract base class
        JaninoEventEvaluatorBase evaluator = new JaninoEventEvaluatorBase() {
            // no additional behaviour needed for this test
        };

        // Use reflection to obtain the internal matcher list
        Field matcherListField = JaninoEventEvaluatorBase.class.getDeclaredField("matcherList");
        matcherListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> matcherList = (List<Object>) matcherListField.get(evaluator);

        // Verify the list is initially empty
        assertThat("matcher list should start empty", matcherList, Matchers.empty());

        // Act: add a mock matcher
        Matcher mockMatcher = Mockito.mock(Matcher.class);
        evaluator.addMatcher(mockMatcher);

        // Assert: the matcher list now contains exactly the mock matcher
        assertThat("matcher list should contain one element after addMatcher", matcherList, Matchers.hasSize(1));
        assertSame("the stored matcher should be the one we added", mockMatcher, matcherList.get(0));
    }
}
