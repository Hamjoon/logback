package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link DefaultProcessor#getPhaseOneFilter()}.
 *
 * The test verifies that:
 * <ul>
 *   <li>The returned filter is not {@code null}.</li>
 *   <li>Repeated invocations return the same instance (i.e. the filter is cached).</li>
 *   <li>The filter can be invoked without throwing an exception for a generic {@link Model} instance.</li>
 * </ul>
 */
public class DefaultProcessor_getPhaseOneFilter_4_SBTest {

    @Test
    public void testGetPhaseOneFilter() {
        // Arrange: create a DefaultProcessor with mocked dependencies.
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);

        // Act: obtain the phase‑one filter.
        ChainedModelFilter firstCall = processor.getPhaseOneFilter();

        // Assert: the filter must be non‑null.
        assertNotNull("Phase‑one filter should not be null", firstCall);

        // Act again: obtain the filter a second time.
        ChainedModelFilter secondCall = processor.getPhaseOneFilter();

        // Assert: both calls must return the same instance.
        assertSame("Phase‑one filter should be cached and identical across calls", firstCall, secondCall);

        // Additional sanity check: invoking the filter with a generic Model should not fail.
        // We use a Mockito mock for Model because the concrete implementation is irrelevant for this test.
        Model dummyModel = Mockito.mock(Model.class);
        try {
            FilterReply reply = firstCall.decide(dummyModel);
            // The exact reply is implementation‑specific; we only assert that a reply is produced.
            assertNotNull("Filter should return a non‑null FilterReply", reply);
        } catch (Exception e) {
            fail("Invoking decide on the phase‑one filter should not throw an exception, but got: " + e);
        }
    }
}
