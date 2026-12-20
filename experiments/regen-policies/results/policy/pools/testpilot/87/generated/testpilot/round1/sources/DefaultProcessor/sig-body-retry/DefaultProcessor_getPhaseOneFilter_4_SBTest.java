package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.BasicContext;
import ch.qos.logback.core.model.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultProcessor_getPhaseOneFilter_4_SBTest {

    @Test
    public void testGetPhaseOneFilter() {
        // Arrange: create the required Context and ModelInterpretationContext
        Context context = new BasicContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // Create a fresh DefaultProcessor instance with the proper constructor arguments
        DefaultProcessor processor = new DefaultProcessor(context, mic);

        // Act: retrieve the phase‑one filter twice
        ChainedModelFilter firstCall = processor.getPhaseOneFilter();
        ChainedModelFilter secondCall = processor.getPhaseOneFilter();

        // Assert: the filter should never be null
        assertNotNull("Phase‑one filter must not be null", firstCall);
        // Assert: subsequent calls must return the same instance (cached)
        assertSame("Phase‑one filter should be cached and identical across calls",
                firstCall, secondCall);
    }
}
