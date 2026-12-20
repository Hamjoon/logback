package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PropertyModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object must be a non‑null PropertyModelHandler
        assertNotNull("makeInstance returned null", handler);
        assertTrue("Returned handler is not a PropertyModelHandler",
                handler instanceof PropertyModelHandler);

        // Additionally verify that the internal context reference is the one we passed
        PropertyModelHandler pmh = (PropertyModelHandler) handler;
        Field contextField = PropertyModelHandler.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(pmh);
        assertSame("The handler does not retain the supplied Context", mockContext, actualContext);
    }
}
