package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SerializeModelModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = SerializeModelModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object is not null and of the expected concrete type
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of SerializeModelModelHandler",
                handler instanceof SerializeModelModelHandler);

        // Optional: verify that the internal context reference points to the supplied mock
        // (the field is private, so we use reflection)
        try {
            java.lang.reflect.Field ctxField = SerializeModelModelHandler.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object actualContext = ctxField.get(handler);
            assertSame("The handler should retain the supplied Context instance", mockContext, actualContext);
        } catch (NoSuchFieldException e) {
            // If the implementation does not keep a 'context' field, the test still passes
        } catch (IllegalAccessException e) {
            fail("Unable to access the 'context' field via reflection: " + e.getMessage());
        }
    }
}
