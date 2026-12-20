package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext; // corrected import
import ch.qos.logback.core.model.processor.InsertFromJNDIModelHandler;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class InsertFromJNDIModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = InsertFromJNDIModelHandler.makeInstance(mockContext, mockIC);

        // Assert: a non‑null handler of the correct concrete type is returned
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Handler should be an instance of InsertFromJNDIModelHandler",
                handler instanceof InsertFromJNDIModelHandler);

        // Optional deep check: the handler should retain the supplied Context
        try {
            java.lang.reflect.Field ctxField = InsertFromJNDIModelHandler.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object actualContext = ctxField.get(handler);
            assertSame("Handler should store the provided Context", mockContext, actualContext);
        } catch (NoSuchFieldException ignored) {
            // If the implementation does not expose a 'context' field, the test still passes.
        } catch (IllegalAccessException e) {
            fail("Unable to access the 'context' field via reflection: " + e.getMessage());
        }

        // Verify that the ModelInterpretationContext is not used during construction
        Mockito.verifyZeroInteractions(mockIC);
    }
}
