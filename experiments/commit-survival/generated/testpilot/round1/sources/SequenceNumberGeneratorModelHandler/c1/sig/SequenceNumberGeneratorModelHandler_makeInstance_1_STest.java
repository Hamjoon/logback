package ch.qos.logback.core.model.processor;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.SequenceNumberGeneratorModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Unit test for {@link SequenceNumberGeneratorModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 *
 * The test verifies that:
 * <ul>
 *   <li>The factory method returns a non‑null handler.</li>
 *   <li>The returned handler is an instance of {@link SequenceNumberGeneratorModelHandler}.</li>
 *   <li>The handler stores the supplied {@link Context} instance.</li>
 *   <li>The handler is configured to handle {@link ch.qos.logback.core.model.SequenceNumberGeneratorModel}.</li>
 * </ul>
 */
public class SequenceNumberGeneratorModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = SequenceNumberGeneratorModelHandler.makeInstance(mockContext, mockMic);

        // Assert: basic sanity checks
        assertNotNull("makeInstance should never return null", handler);
        assertTrue("Handler should be an instance of SequenceNumberGeneratorModelHandler",
                handler instanceof SequenceNumberGeneratorModelHandler);

        // The ModelHandlerBase class (the superclass) holds the Context in a private field named "context".
        // Use reflection to verify that the field was correctly set.
        Field contextField = handler.getClass().getSuperclass().getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("The handler must retain the Context supplied to makeInstance", mockContext, actualContext);

        // Verify that the handler is configured to handle SequenceNumberGeneratorModel.
        // ModelHandlerBase has a protected field "modelClass" that stores the class it handles.
        Field modelClassField = handler.getClass().getSuperclass().getDeclaredField("modelClass");
        modelClassField.setAccessible(true);
        Object modelClass = modelClassField.get(handler);
        assertEquals("Handler should be configured for SequenceNumberGeneratorModel",
                ch.qos.logback.core.model.SequenceNumberGeneratorModel.class, modelClass);
    }
}
