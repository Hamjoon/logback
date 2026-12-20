package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import org.mockito.Mockito;

/**
 * Tests the static factory method {@code ImportModelHandler.makeInstance}.
 */
public class ImportModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ImportModelHandler.makeInstance(mockContext, mockMic);

        // Assert: a non‑null handler is returned and it is an ImportModelHandler
        assertNotNull("makeInstance should not return null", handler);
        assertThat("Returned handler should be an ImportModelHandler",
                handler, instanceOf(ImportModelHandler.class));

        // Optional sanity check: the handler should retain the supplied context.
        // Since ImportModelHandler does not expose the context, we use reflection.
        try {
            java.lang.reflect.Field ctxField = ImportModelHandler.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object storedContext = ctxField.get(handler);
            assertSame("Handler should store the provided Context instance", mockContext, storedContext);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the implementation changes and the field is not present, fail the test.
            fail("Unable to verify stored context via reflection: " + e.getMessage());
        }
    }
}
