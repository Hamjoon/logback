package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link DefaultProcessor#getPhaseTwoFilter()}.
 *
 * The test verifies that:
 * <ul>
 *   <li>The returned filter is never {@code null}.</li>
 *   <li>Repeated invocations return the exact same instance (the filter is cached).</li>
 *   <li>The instance is of the expected inner type {@code DefaultProcessor.ChainedModelFilter}.</li>
 * </ul>
 */
public class DefaultProcessor_getPhaseTwoFilter_5_SBTest {

    @Test
    public void testGetPhaseTwoFilter() {
        // Arrange: create a processor with the required constructor arguments.
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);

        // Act: obtain the phase‑two filter twice.
        Object filterFirst = processor.getPhaseTwoFilter();
        Object filterSecond = processor.getPhaseTwoFilter();

        // Assert: the filter is not null.
        assertNotNull("The phase‑two filter should not be null", filterFirst);

        // Assert: both calls return the same instance.
        assertSame("Subsequent calls must return the same filter instance", filterFirst, filterSecond);

        // Assert: the instance is of the expected inner class type.
        // The inner class is not public, so we check its name via reflection.
        String expectedInnerClassName = "DefaultProcessor$ChainedModelFilter";
        assertTrue(
                "Filter should be an instance of DefaultProcessor.ChainedModelFilter, but was: "
                        + filterFirst.getClass().getName(),
                filterFirst.getClass().getName().endsWith(expectedInnerClassName));
    }
}
