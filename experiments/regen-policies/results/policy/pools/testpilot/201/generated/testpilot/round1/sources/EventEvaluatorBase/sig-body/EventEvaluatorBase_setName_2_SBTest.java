package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link EventEvaluatorBase#setName(String)}.
 */
public class EventEvaluatorBase_setName_2_SBTest {

    @Test
    public void testSetName() throws Exception {
        // Create a concrete instance of the abstract EventEvaluatorBase
        EventEvaluatorBase<Object> evaluator = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                return false; // dummy implementation
            }
        };

        // First call should set the name without error
        evaluator.setName("firstName");

        // Verify that the internal field 'name' now holds the expected value
        Field nameField = EventEvaluatorBase.class.getDeclaredField("name");
        nameField.setAccessible(true);
        Object storedName = nameField.get(evaluator);
        assertThat(storedName, is((Object) "firstName"));

        // Second call must throw IllegalStateException
        try {
            evaluator.setName("secondName");
            fail("Expected IllegalStateException when setting name a second time");
        } catch (IllegalStateException ise) {
            assertThat(ise.getMessage(), containsString("name has been already set"));
        }
    }
}
