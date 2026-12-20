package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SiftProcessor_getModelInterpretationContext_1_SBTest {

    @Test
    public void testGetModelInterpretationContext() {
        // Arrange: create mocks for the required constructor arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // SiftProcessor requires a Context and a ModelInterpretationContext in its constructor
        SiftProcessor<Object> processor = new SiftProcessor<>(mockContext, mockMic);

        // Act: retrieve the ModelInterpretationContext via the method under test
        ModelInterpretationContext returnedMic = processor.getModelInterpretationContext();

        // Assert: the returned instance should be the same mock we supplied to the constructor
        assertSame(
                "The returned ModelInterpretationContext should be the one passed to the constructor",
                mockMic,
                returnedMic
        );
    }
}
