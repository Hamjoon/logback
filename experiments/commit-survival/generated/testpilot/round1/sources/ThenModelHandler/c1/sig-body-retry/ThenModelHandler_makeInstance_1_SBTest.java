package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ThenModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ThenModelHandler.makeInstance(mockContext, mockIc);

        // Assert: the returned object must be a non‑null ThenModelHandler
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of ThenModelHandler",
                handler instanceof ThenModelHandler);

        // Additionally verify that the handler kept a reference to the supplied Context.
        // The Context field may be declared in the concrete class or a superclass,
        // so we look it up on the actual runtime class.
        Field contextField = handler.getClass().getDeclaredField("context");
        contextField.setAccessible(true);
        Object storedContext = contextField.get(handler);
        assertSame("Handler should store the Context passed to makeInstance",
                mockContext, storedContext);
    }
}
