package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit test for {@link DefaultProcessor#getPhaseOneFilter()}.
 *
 * The test verifies that the method returns a non‑null {@link ModelFilter}
 * (specifically a {@link ChainedModelFilter}) and that the filter's
 * {@code decide} method returns {@link FilterReply#NEUTRAL} for a generic
 * {@link Model} instance. This reflects the default behaviour of the
 * phase‑one filter in Logback's {@code DefaultProcessor}.
 */
public class DefaultProcessor_getPhaseOneFilter_4_STest {

    @Test
    public void testGetPhaseOneFilter() {
        // Arrange: create a DefaultProcessor with mocked Context and ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);

        // Act: obtain the phase‑one filter
        ModelFilter phaseOneFilter = processor.getPhaseOneFilter();

        // Assert: the filter must be non‑null and of the expected type
        assertNotNull("Phase‑one filter should not be null", phaseOneFilter);
        assertThat("Phase‑one filter should be a ChainedModelFilter",
                phaseOneFilter, instanceOf(ChainedModelFilter.class));

        // Arrange: a generic Model mock
        Model mockModel = Mockito.mock(Model.class);

        // Act: invoke the filter's decide method
        FilterReply reply = phaseOneFilter.decide(mockModel);

        // Assert: the default implementation should return NEUTRAL
        assertEquals("Default phase‑one filter should return NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }
}
