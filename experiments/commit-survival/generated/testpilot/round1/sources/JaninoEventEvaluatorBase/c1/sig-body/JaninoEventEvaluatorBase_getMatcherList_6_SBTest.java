package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the {@link JaninoEventEvaluatorBase#getMatcherList()} method.
 */
public class JaninoEventEvaluatorBase_getMatcherList_6_SBTest {

    /**
     * A minimal concrete subclass of {@link JaninoEventEvaluatorBase} so that we can
     * instantiate it. The {@code evaluate} method is not used in this test.
     */
    private static class ConcreteEvaluator extends JaninoEventEvaluatorBase {
        @Override
        public boolean evaluate(Object event) {
            return false;
        }
    }

    @Test
    public void testGetMatcherList() throws Exception {
        // Arrange: create a concrete evaluator instance
        ConcreteEvaluator evaluator = new ConcreteEvaluator();

        // The matcherList field is declared in JaninoEventEvaluatorBase (private or protected).
        // Use reflection to set a known list instance.
        Field matcherListField = JaninoEventEvaluatorBase.class.getDeclaredField("matcherList");
        matcherListField.setAccessible(true);
        List<Object> expectedList = new ArrayList<>();
        expectedList.add(new Object()); // dummy element to prove the list is the same instance
        matcherListField.set(evaluator, expectedList);

        // Act: retrieve the list via the public getter
        List<?> actualList = evaluator.getMatcherList();

        // Assert: the returned list should be the exact same instance we injected
        assertSame("getMatcherList should return the list that was set internally",
                expectedList, actualList);

        // Additionally, verify that modifications to the returned list affect the internal state
        Object newElement = new Object();
        actualList.add(newElement);
        assertTrue("Internal list should contain the newly added element",
                expectedList.contains(newElement));
    }
}
