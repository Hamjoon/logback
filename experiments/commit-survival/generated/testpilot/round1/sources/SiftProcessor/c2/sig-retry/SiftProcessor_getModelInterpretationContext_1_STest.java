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
        // Arrange: create mocks for Context and ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        // Stub the ModelInterpretationContext to return the mock Context
        Mockito.when(mockMic.getContext()).thenReturn(mockContext);

        // SiftProcessor requires Context and ModelInterpretationContext in its constructor
        SiftProcessor processor = new SiftProcessor(mockContext, mockMic);

        // Act: obtain the ModelInterpretationContext from the processor
        ModelInterpretationContext mic = processor.getModelInterpretationContext();

        // Assert: the returned object is the same instance that was supplied
        assertNotNull("ModelInterpretationContext should not be null", mic);
        assertSame("ModelInterpretationContext should be the instance supplied to the processor",
                mockMic, mic);
        // Assert: the ModelInterpretationContext holds the same Context that was set on the processor
        assertSame("ModelInterpretationContext should reference the Context supplied to the processor",
                mockContext, mic.getContext());

        // Assert: subsequent calls return the same instance (cached)
        ModelInterpretationContext micAgain = processor.getModelInterpretationContext();
        assertSame("Subsequent calls should return the same ModelInterpretationContext instance",
                mic, micAgain);
    }
}
