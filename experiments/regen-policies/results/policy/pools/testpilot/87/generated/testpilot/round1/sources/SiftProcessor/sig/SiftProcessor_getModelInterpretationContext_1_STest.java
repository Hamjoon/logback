package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Unit test for {@link SiftProcessor#getModelInterpretationContext()}.
 */
public class SiftProcessor_getModelInterpretationContext_1_STest {

    @Test
    public void testGetModelInterpretationContext() throws Exception {
        // Create a concrete instance of the abstract SiftProcessor
        SiftProcessor<Object> processor = new SiftProcessor<Object>() {
            @Override
            public void start() { /* no‑op */ }

            @Override
            public void stop() { /* no‑op */ }

            @Override
            public boolean isStarted() { return false; }
        };

        // Initially the model interpretation context should be null
        assertNull("ModelInterpretationContext should be null before being set",
                processor.getModelInterpretationContext());

        // Prepare a ModelInterpretationContext instance
        ModelInterpretationContext mic = new ModelInterpretationContext(new DefaultProcessor());

        // Use reflection to inject the context (the field is protected in SiftProcessor)
        Field micField = SiftProcessor.class.getDeclaredField("modelInterpretationContext");
        micField.setAccessible(true);
        micField.set(processor, mic);

        // Verify that the getter returns the exact instance we injected
        ModelInterpretationContext returned = processor.getModelInterpretationContext();
        assertThat("Getter should return the same ModelInterpretationContext that was set",
                returned, Matchers.sameInstance(mic));
    }
}
