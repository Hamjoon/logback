package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link DefaultProcessor#getPhaseTwoFilter()}.
 *
 * The test verifies that the {@code getPhaseTwoFilter()} method returns the exact
 * instance stored in the private {@code phaseTwoFilter} field.  Because the
 * field is package‑private and has no public setter, the test uses reflection
 * to inject a mock filter and then asserts that the getter returns that same
 * mock.
 */
public class DefaultProcessor_getPhaseTwoFilter_5_SBTest {

    @Test
    public void testGetPhaseTwoFilter() throws Exception {
        // Arrange: create a DefaultProcessor instance
        DefaultProcessor processor = new DefaultProcessor();

        // Create a mock of the inner class ChainedModelFilter
        DefaultProcessor.ChainedModelFilter mockFilter = Mockito.mock(DefaultProcessor.ChainedModelFilter.class);
        Mockito.when(mockFilter.decide(Mockito.any(Model.class))).thenReturn(FilterReply.NEUTRAL);

        // Use reflection to set the private field 'phaseTwoFilter' to the mock
        Field phaseTwoField = DefaultProcessor.class.getDeclaredField("phaseTwoFilter");
        phaseTwoField.setAccessible(true);
        phaseTwoField.set(processor, mockFilter);

        // Act: retrieve the filter via the public getter
        DefaultProcessor.ChainedModelFilter returnedFilter = processor.getPhaseTwoFilter();

        // Assert: the returned filter is the same instance we injected
        assertSame("The getter should return the exact instance stored in the field", mockFilter, returnedFilter);
    }
}
