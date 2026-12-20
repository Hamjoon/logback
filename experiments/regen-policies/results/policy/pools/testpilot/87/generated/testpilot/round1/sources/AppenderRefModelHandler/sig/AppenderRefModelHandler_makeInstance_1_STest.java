package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Unit test for {@link AppenderRefModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class AppenderRefModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mock Context and ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = AppenderRefModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the handler is correctly created
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of AppenderRefModelHandler",
                handler instanceof AppenderRefModelHandler);

        // The handler should report the correct model class it handles
        assertThat("Handler should handle AppenderRefModel",
                handler.getModelClass(), equalTo((Class<?>) AppenderRefModel.class));

        // Verify that the handler retained the supplied Context and InterpretationContext
        // (using reflection because the fields are private)
        try {
            java.lang.reflect.Field ctxField = AppenderRefModelHandler.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object ctxValue = ctxField.get(handler);
            assertSame("Context should be the one supplied to makeInstance", mockContext, ctxValue);

            java.lang.reflect.Field icField = AppenderRefModelHandler.class.getDeclaredField("interpretationContext");
            icField.setAccessible(true);
            Object icValue = icField.get(handler);
            assertSame("InterpretationContext should be the one supplied to makeInstance", mockMic, icValue);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Expected private fields 'context' and 'interpretationContext' to exist: " + e);
        }
    }
}
