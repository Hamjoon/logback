package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SiftProcessor#getModelInterpretationContext()}.
 */
public class SiftProcessor_getModelInterpretationContext_1_STest {

    @Test
    public void testGetModelInterpretationContext() {
        // Arrange: create mocks for the required constructor arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: instantiate SiftProcessor with the mocks
        SiftProcessor<Object> processor = new SiftProcessor<>(mockContext, mockMic);
        ModelInterpretationContext result = processor.getModelInterpretationContext();

        // Assert: the returned context is the same instance that was supplied to the constructor
        assertSame(
                "The returned ModelInterpretationContext should be the one that was set via the constructor",
                mockMic,
                result
        );
    }
}
