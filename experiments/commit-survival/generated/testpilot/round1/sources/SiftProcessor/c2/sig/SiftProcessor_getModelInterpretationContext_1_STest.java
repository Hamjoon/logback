package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SiftProcessor#getModelInterpretationContext()}.
 */
public class SiftProcessor_getModelInterpretationContext_1_STest {

    @Test
    public void testGetModelInterpretationContext() {
        // Arrange: create a SiftProcessor and inject a mock Context
        SiftProcessor processor = new SiftProcessor();
        Context mockContext = Mockito.mock(Context.class);
        processor.setContext(mockContext);

        // Act: obtain the ModelInterpretationContext
        ModelInterpretationContext mic = processor.getModelInterpretationContext();

        // Assert: the returned object is not null
        assertNotNull("ModelInterpretationContext should not be null", mic);
        // Assert: the ModelInterpretationContext holds the same Context that was set on the processor
        assertSame("ModelInterpretationContext should reference the Context supplied to the processor",
                mockContext, mic.getContext());
        // Assert: subsequent calls return the same instance (cached)
        ModelInterpretationContext micAgain = processor.getModelInterpretationContext();
        assertSame("Subsequent calls should return the same ModelInterpretationContext instance",
                mic, micAgain);
    }
}
