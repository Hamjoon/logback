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
        // -----------------------------------------------------------------
        // 1. Create a processor with a *null* ModelInterpretationContext.
        //    This is allowed by the constructor – it simply stores the
        //    reference without any further checks.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        SiftProcessor<Object> processor = new SiftProcessor<Object>(mockContext, null) {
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

        // -----------------------------------------------------------------
        // 2. Create a real ModelInterpretationContext instance.
        //    Its constructor needs a Context and a parent ModelInterpretationContext
        //    (which can be null for a top‑level instance).
        // -----------------------------------------------------------------
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, null);

        // -----------------------------------------------------------------
        // 3. Inject the instance via reflection (the field is protected).
        // -----------------------------------------------------------------
        Field micField = SiftProcessor.class.getDeclaredField("modelInterpretationContext");
        micField.setAccessible(true);
        micField.set(processor, mic);

        // Verify that the getter returns the exact instance we injected
        ModelInterpretationContext returned = processor.getModelInterpretationContext();
        assertThat("Getter should return the same ModelInterpretationContext that was set",
                returned, Matchers.sameInstance(mic));
    }
}
