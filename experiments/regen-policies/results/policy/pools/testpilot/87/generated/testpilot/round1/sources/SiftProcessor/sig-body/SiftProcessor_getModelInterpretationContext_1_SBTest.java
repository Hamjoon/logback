package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SiftProcessor_getModelInterpretationContext_1_SBTest {

    @Test
    public void testGetModelInterpretationContext() throws Exception {
        // Arrange: create a SiftProcessor instance and a mock ModelInterpretationContext
        SiftProcessor processor = new SiftProcessor();
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // The field 'mic' is declared in the superclass DefaultProcessor and is protected.
        // Use reflection to inject our mock into the processor instance.
        Field micField = DefaultProcessor.class.getDeclaredField("mic");
        micField.setAccessible(true);
        micField.set(processor, mockMic);

        // Act: retrieve the ModelInterpretationContext via the method under test
        ModelInterpretationContext returnedMic = processor.getModelInterpretationContext();

        // Assert: the returned instance should be the same mock we injected
        assertSame("The returned ModelInterpretationContext should be the one set via reflection",
                mockMic, returnedMic);
    }
}
