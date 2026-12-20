package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SiftProcessor_getModelInterpretationContext_1_SBTest {

    @Test
    public void testGetModelInterpretationContext() throws Exception {
        // Create the processor under test.
        // SiftProcessor requires a Context and an initial ModelInterpretationContext.
        // We provide a mock Context and a null ModelInterpretationContext so that the
        // internal field starts out as null (the state we want to verify).
        Context mockContext = Mockito.mock(Context.class);
        SiftProcessor processor = new SiftProcessor(mockContext, null);

        // 1) By default the internal ModelInterpretationContext should be null
        assertNull("Expected mic to be null before any assignment", processor.getModelInterpretationContext());

        // 2) Inject a mock ModelInterpretationContext via reflection
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        Field micField = SiftProcessor.class.getDeclaredField("mic");
        micField.setAccessible(true);
        micField.set(processor, mockMic);

        // 3) Verify that the getter returns the exact instance we injected
        ModelInterpretationContext returnedMic = processor.getModelInterpretationContext();
        assertSame("Getter should return the same ModelInterpretationContext that was set", mockMic, returnedMic);
    }
}
