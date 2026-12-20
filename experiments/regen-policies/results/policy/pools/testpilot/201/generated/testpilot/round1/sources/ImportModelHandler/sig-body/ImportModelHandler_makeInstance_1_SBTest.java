package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ImportModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ImportModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object is not null and of the expected type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an ImportModelHandler",
                handler instanceof ImportModelHandler);

        // Additionally verify that the handler holds the same Context instance that was passed.
        // The ImportModelHandler stores the Context in a private field named 'context'.
        Field contextField = ImportModelHandler.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object storedContext = contextField.get(handler);
        assertSame("Handler should retain the supplied Context instance", mockContext, storedContext);
    }
}
