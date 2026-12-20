package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ImplicitModelHandler_makeInstance_2_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create a mock for the required Context collaborator
        Context mockContext = Mockito.mock(Context.class);

        // Act: invoke the static factory method with a null ModelInterpretationContext
        // (the method tolerates a null second argument – we only need to verify that the
        // Context is stored correctly)
        ImplicitModelHandler handler = ImplicitModelHandler.makeInstance(mockContext, null);

        // Assert: the handler is not null
        assertNotNull("Handler should not be null", handler);

        // Use reflection to verify that the internal 'context' field was set correctly
        Field contextField = ImplicitModelHandler.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("Context field should contain the mock context", mockContext, actualContext);
    }
}
