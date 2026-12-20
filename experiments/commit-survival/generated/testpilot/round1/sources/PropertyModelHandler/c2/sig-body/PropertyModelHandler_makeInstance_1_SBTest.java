package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class PropertyModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(mockContext, mockIC);

        // Assert: the returned object is a non‑null PropertyModelHandler
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of PropertyModelHandler",
                handler instanceof PropertyModelHandler);

        // Additionally verify that the handler holds the same Context instance that was passed in.
        // The 'context' field in PropertyModelHandler is package‑private, so we use reflection.
        try {
            java.lang.reflect.Field ctxField = PropertyModelHandler.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object actualContext = ctxField.get(handler);
            assertSame("Handler should retain the supplied Context", mockContext, actualContext);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access 'context' field via reflection: " + e);
        }
    }
}
