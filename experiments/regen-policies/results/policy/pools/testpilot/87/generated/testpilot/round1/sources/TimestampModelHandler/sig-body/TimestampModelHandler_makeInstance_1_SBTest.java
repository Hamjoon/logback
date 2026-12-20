package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.TimestampModelHandler;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class TimestampModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = TimestampModelHandler.makeInstance(mockContext, mockIC);

        // Assert: the returned object is non‑null and of the expected type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be a TimestampModelHandler",
                handler instanceof TimestampModelHandler);

        // Additionally verify that the handler holds the same Context instance that was passed in.
        // The Context field is defined in the superclass ModelHandlerBase; we access it via reflection.
        try {
            java.lang.reflect.Field ctxField = ModelHandlerBase.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object actualContext = ctxField.get(handler);
            assertSame("Handler should retain the supplied Context instance", mockContext, actualContext);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection on ModelHandlerBase.context failed: " + e);
        }
    }
}
