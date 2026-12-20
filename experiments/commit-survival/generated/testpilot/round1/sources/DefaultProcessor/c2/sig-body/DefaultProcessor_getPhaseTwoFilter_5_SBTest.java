package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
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
        // Arrange: create a processor and give it a mock Context (required by ContextAwareBase)
        Context mockContext = Mockito.mock(Context.class);
        DefaultProcessor processor = new DefaultProcessor();
        processor.setContext(mockContext);   // ContextAwareBase provides a public setter

        // Act: obtain the phase‑two filter twice
        DefaultProcessor.ChainedModelFilter filterFirst = processor.getPhaseTwoFilter();
        DefaultProcessor.ChainedModelFilter filterSecond = processor.getPhaseTwoFilter();

        // Assert: the filter is not null
        assertNotNull("The phase‑two filter should not be null", filterFirst);

        // Assert: both calls return the same instance
        assertSame("Subsequent calls must return the same filter instance", filterFirst, filterSecond);

        // Assert: the instance is of the expected inner class type
        assertThat("Filter should be an instance of DefaultProcessor.ChainedModelFilter",
                filterFirst, Matchers.instanceOf(DefaultProcessor.ChainedModelFilter.class));
    }
}
