package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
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
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ImportModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object must be a non‑null ImportModelHandler
        assertNotNull("makeInstance should not return null", handler);
        assertThat("Returned handler should be an ImportModelHandler",
                handler, instanceOf(ImportModelHandler.class));

        // Additionally verify that the handler holds the same Context instance
        // (ImportModelHandler stores the Context in a protected field named 'context')
        // Use reflection because the field is not public.
        try {
            java.lang.reflect.Field ctxField = ImportModelHandler.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object storedContext = ctxField.get(handler);
            assertSame("ImportModelHandler should retain the supplied Context",
                    mockContext, storedContext);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to verify stored Context via reflection: " + e.getMessage());
        }
    }
}
