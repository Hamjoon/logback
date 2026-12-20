package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.EventEvaluatorModel;
import org.junit.Test;
import org.mockito.Mockito;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class EventEvaluatorModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create a mock Context (the other argument can be null for this test)
        Context mockContext = Mockito.mock(Context.class);

        // Act: invoke the static factory method
        EventEvaluatorModelHandler handler = EventEvaluatorModelHandler.makeInstance(mockContext, null);

        // Assert: basic contract of the returned handler
        assertNotNull("Handler should not be null", handler);
        assertEquals("Handler should be associated with EventEvaluatorModel class",
                EventEvaluatorModel.class, handler.getModelClass());

        // The handler must provide a non‑null Action instance
        Action action = handler.getAction();
        assertNotNull("Action should not be null", action);
        assertThat("Action should be an instance of Action", action, Matchers.instanceOf(Action.class));

        // The handler must expose a nested component registry of the expected type
        assertNotNull("Component registry should not be null", handler.getComponentRegistry());
        assertThat("Component registry should be a DefaultNestedComponentRegistry",
                handler.getComponentRegistry(), Matchers.instanceOf(DefaultNestedComponentRegistry.class));
    }
}
