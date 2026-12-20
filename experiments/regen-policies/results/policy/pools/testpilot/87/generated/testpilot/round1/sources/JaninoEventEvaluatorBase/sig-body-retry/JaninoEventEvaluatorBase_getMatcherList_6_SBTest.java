package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link JaninoEventEvaluatorBase#getMatcherList()}.
 */
public class JaninoEventEvaluatorBase_getMatcherList_6_SBTest {

    @Test
    public void testGetMatcherList() throws Exception {
        // Create a concrete instance of the abstract base class
        JaninoEventEvaluatorBase evaluator = new JaninoEventEvaluatorBase() {
            @Override
            public boolean evaluate(Object event) {
                // trivial implementation – not used in this test
                return false;
            }

            @Override
            public Map<String, Object> getParameterValues(Object event) {
                // not needed for this test – return an empty map
                return Collections.emptyMap();
            }
        };

        // Prepare a list with a mocked Matcher
        List<Matcher> expectedList = new ArrayList<>();
        Matcher mockMatcher = Mockito.mock(Matcher.class);
        expectedList.add(mockMatcher);

        // Inject the list into the private/protected field 'matcherList' via reflection
        Field matcherListField = JaninoEventEvaluatorBase.class.getDeclaredField("matcherList");
        matcherListField.setAccessible(true);
        matcherListField.set(evaluator, expectedList);

        // Retrieve the list through the public getter
        List<Matcher> actualList = evaluator.getMatcherList();

        // Verify that the returned list is the same instance we injected
        assertSame("The returned list should be the same instance that was set", expectedList, actualList);

        // Verify the contents of the list
        assertThat("The list should contain exactly the mocked matcher", actualList, contains(mockMatcher));
        assertEquals("The list size should be 1", 1, actualList.size());
    }
}
