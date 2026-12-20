package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DefaultProcessor#getPhaseTwoFilter()}.
 */
public class DefaultProcessor_getPhaseTwoFilter_5_SBTest {

    @Test
    public void testGetPhaseTwoFilter() {
        // Arrange – create the minimal collaborators required by the DefaultProcessor ctor
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act – instantiate the processor and retrieve the phase‑two filter
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);
        Object filterFirstCall = processor.getPhaseTwoFilter();
        Object filterSecondCall = processor.getPhaseTwoFilter();

        // Assert – the filter should be non‑null and the same instance on repeated calls
        assertNotNull("Phase‑two filter must not be null", filterFirstCall);
        assertSame("Subsequent calls must return the same filter instance",
                filterFirstCall, filterSecondCall);
    }
}
