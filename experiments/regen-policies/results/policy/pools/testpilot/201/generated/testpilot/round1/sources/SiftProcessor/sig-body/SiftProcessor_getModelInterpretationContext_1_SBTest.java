package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SiftProcessor_getModelInterpretationContext_1_SBTest {

    @Test
    public void testGetModelInterpretationContext() throws Exception {
        // Create a concrete instance of SiftProcessor
        SiftProcessor siftProcessor = new SiftProcessor();

        // Initially the internal ModelInterpretationContext should be null
        assertThat(siftProcessor.getModelInterpretationContext(), is(nullValue()));

        // Prepare a mock ModelInterpretationContext
        ModelInterpretationContext mockMic = org.mockito.Mockito.mock(ModelInterpretationContext.class);

        // Use reflection to inject the mock into the private 'mic' field
        Field micField = SiftProcessor.class.getDeclaredField("mic");
        micField.setAccessible(true);
        micField.set(siftProcessor, mockMic);

        // Verify that the getter returns the exact instance we injected
        ModelInterpretationContext returnedMic = siftProcessor.getModelInterpretationContext();
        assertThat(returnedMic, is(sameInstance(mockMic)));
    }
}
