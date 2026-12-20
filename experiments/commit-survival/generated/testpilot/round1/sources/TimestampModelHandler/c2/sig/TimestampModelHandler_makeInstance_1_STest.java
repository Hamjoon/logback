package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.model.ModelHandlerBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimestampModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handlerBase = TimestampModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object is a TimestampModelHandler
        assertNotNull(handlerBase);
        assertThat(handlerBase, instanceOf(TimestampModelHandler.class));

        // Use reflection to inspect the private fields of TimestampModelHandler
        // 1. Verify the Action field
        Field actionField = TimestampModelHandler.class.getDeclaredField("action");
        actionField.setAccessible(true);
        Action action = (Action) actionField.get(handlerBase);
        assertNotNull(action);
        assertThat(action, instanceOf(TimestampAction.class));

        // 2. Verify the Action's context is the mock we supplied
        Field ctxField = Action.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        Context actionContext = (Context) ctxField.get(action);
        assertSame(mockContext, actionContext);

        // 3. Verify the Action's scope is LOCAL
        Field scopeField = Action.class.getDeclaredField("scope");
        scopeField.setAccessible(true);
        ActionUtil.Scope scope = (ActionUtil.Scope) scopeField.get(action);
        assertEquals(ActionUtil.Scope.LOCAL, scope);

        // 4. Verify the ModelInterpretationContext field of the handler
        Field micField = TimestampModelHandler.class.getDeclaredField("modelInterpretationContext");
        micField.setAccessible(true);
        ModelInterpretationContext micValue = (ModelInterpretationContext) micField.get(handlerBase);
        assertSame(mockMic, micValue);
    }
}
