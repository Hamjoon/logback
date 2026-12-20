package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FilterAttachableImpl#addFilter(Filter)}.
 */
public class FilterAttachableImpl_addFilter_1_SBTest {

    @Test
    public void testAddFilter() {
        // Arrange: create a FilterAttachableImpl instance and a mock Filter
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = (Filter<String>) Mockito.mock(Filter.class);

        // Act: add the mock filter
        attachable.addFilter(mockFilter);

        // Assert: the internal filter list should contain exactly the added filter
        assertEquals("Filter list size should be 1 after adding a filter", 1,
                attachable.getCopyOfAttachedFiltersList().size());
        assertSame("The filter stored in the list should be the same instance that was added",
                mockFilter, attachable.getCopyOfAttachedFiltersList().get(0));
    }
}
