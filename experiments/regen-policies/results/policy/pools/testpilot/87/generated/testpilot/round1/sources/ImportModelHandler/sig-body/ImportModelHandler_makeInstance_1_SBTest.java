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
        ModelHandlerBase result = ImportModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the result should be a non‑null ImportModelHandler instance
        assertNotNull("makeInstance should not return null", result);
        assertThat("Returned handler should be an ImportModelHandler",
                result, instanceOf(ImportModelHandler.class));
    }
}
