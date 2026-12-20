package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SiftProcessor_getModelInterpretationContext_1_SBTest {

    @Test
    public void testGetModelInterpretationContext() throws Exception {
        // Mock the required constructor arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext initialMic = null; // start with a null MIC

        // Create a concrete instance of SiftProcessor with a null ModelInterpretationContext
        SiftProcessor<Object> siftProcessor = new SiftProcessor<>(mockContext, initialMic);

        // Initially the internal ModelInterpretationContext should be null
        assertThat(siftProcessor.getModelInterpretationContext(), is(nullValue()));

        // Prepare a mock ModelInterpretationContext to inject later
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Use reflection to inject the mock into the private 'mic' field
        Field micField = SiftProcessor.class.getDeclaredField("mic");
        micField.setAccessible(true);
        micField.set(siftProcessor, mockMic);

        // Verify that the getter returns the exact instance we injected
        ModelInterpretationContext returnedMic = siftProcessor.getModelInterpretationContext();
        assertThat(returnedMic, is(sameInstance(mockMic)));
    }
}
