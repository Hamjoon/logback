package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimestampModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange – create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act – invoke the static factory method
        ModelHandlerBase handler = TimestampModelHandler.makeInstance(mockContext, mockMic);

        // Assert – basic contract
        assertNotNull("Handler must not be null", handler);
        assertTrue("Handler must be a TimestampModelHandler",
                handler instanceof TimestampModelHandler);

        // The handler should be configured with the same Context that we passed in.
        // The 'context' field lives in the superclass ModelHandlerBase.
        Field contextField = ModelHandlerBase.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("Context stored in handler must be the one supplied", mockContext, actualContext);

        // The handler should hold a TimestampAction (the concrete Action used for TimestampModel)
        Field actionField = TimestampModelHandler.class.getDeclaredField("action");
        actionField.setAccessible(true);
        Object actionObj = actionField.get(handler);
        assertNotNull("Action field must be initialised", actionObj);
        assertTrue("Action must be an instance of TimestampAction",
                actionObj instanceof TimestampAction);

        // Verify that the TimestampAction has the expected scope (LOCAL)
        Field scopeField = TimestampAction.class.getDeclaredField("scope");
        scopeField.setAccessible(true);
        Object scope = scopeField.get(actionObj);
        assertEquals("TimestampAction should be configured with LOCAL scope",
                ActionUtil.Scope.LOCAL, scope);
    }
}
