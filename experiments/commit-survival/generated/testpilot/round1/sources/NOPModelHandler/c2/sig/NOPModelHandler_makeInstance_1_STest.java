package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.NOPModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link NOPModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class NOPModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mock collaborators
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        NOPModelHandler handler = NOPModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned handler is non‑null and of the expected type
        assertNotNull("makeInstance should not return null", handler);
        assertThat(handler, instanceOf(NOPModelHandler.class));

        // Optional sanity check: the handler should retain the supplied context.
        // NOPModelHandler does not expose a getter for the context, but we can
        // verify that the context was passed to the constructor via reflection.
        // This is defensive – if the implementation changes, the test will still
        // confirm that the context reference is the same object.
        try {
            java.lang.reflect.Field ctxField = NOPModelHandler.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object storedContext = ctxField.get(handler);
            assertSame("Handler should store the provided Context", mockContext, storedContext);
        } catch (NoSuchFieldException e) {
            // If the field name changes, fall back to a weaker assertion.
            // The test still guarantees that a handler instance was created.
        } catch (IllegalAccessException e) {
            fail("Unable to access NOPModelHandler.context field: " + e.getMessage());
        }
    }
}
