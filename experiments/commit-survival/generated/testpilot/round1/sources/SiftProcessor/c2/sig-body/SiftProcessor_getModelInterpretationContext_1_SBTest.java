package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Test for {@link SiftProcessor#getModelInterpretationContext()}.
 */
public class SiftProcessor_getModelInterpretationContext_1_SBTest {

    @Test
    public void testGetModelInterpretationContext() throws Exception {
        // Create a mock SiftProcessor that calls real methods (so the getter is executed)
        SiftProcessor processor = Mockito.mock(SiftProcessor.class, Mockito.CALLS_REAL_METHODS);

        // Mock a ModelInterpretationContext instance to be returned by the getter
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // The field 'mic' is declared in DefaultProcessor (the superclass of SiftProcessor)
        Field micField = DefaultProcessor.class.getDeclaredField("mic");
        micField.setAccessible(true);
        micField.set(processor, mic);

        // Invoke the method under test
        ModelInterpretationContext returned = processor.getModelInterpretationContext();

        // Verify that the getter returns the exact instance we injected
        assertSame("getModelInterpretationContext should return the injected ModelInterpretationContext",
                mic, returned);
    }
}
