package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

/**
 * Tests for {@link FilterAttachableImpl#clearAllFilters()}.
 */
public class FilterAttachableImpl_clearAllFilters_2_SBDTest {

    @Test
    public void testClearAllFilters() {
        // Arrange: create a FilterAttachableImpl and attach two mock filters.
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Filter<Object> filter1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filter2 = (Filter<Object>) Mockito.mock(Filter.class);

        attachable.addFilter(filter1);
        attachable.addFilter(filter2);

        // Verify that the filters were added.
        assertThat(attachable.getCopyOfAttachedFiltersList().size(), is(2));

        // Act: clear all filters.
        attachable.clearAllFilters();

        // Assert: the internal filter list should be empty.
        assertTrue("Filter list should be empty after clearAllFilters()", 
                   attachable.getCopyOfAttachedFiltersList().isEmpty());
    }
}
