package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link FilterAttachableImpl#clearAllFilters()}.
 */
public class FilterAttachableImpl_clearAllFilters_2_SBTest {

    @Test
    public void testClearAllFilters() {
        // Create a FilterAttachableImpl instance for a generic Object type
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        // Verify the filter list starts empty
        assertThat(attachable.getCopyOfFilterList(), is(empty()));

        // Add a mock filter
        @SuppressWarnings("unchecked")
        Filter<Object> mockFilter = (Filter<Object>) Mockito.mock(Filter.class);
        attachable.addFilter(mockFilter);

        // The list should now contain exactly one filter
        assertThat(attachable.getCopyOfFilterList(), hasSize(1));
        assertThat(attachable.getCopyOfFilterList(), contains(mockFilter));

        // Clear all filters
        attachable.clearAllFilters();

        // After clearing, the list must be empty again
        assertThat(attachable.getCopyOfFilterList(), is(empty()));

        // Adding another filter after clearing should work normally
        Filter<Object> secondMock = (Filter<Object>) Mockito.mock(Filter.class);
        attachable.addFilter(secondMock);
        assertThat(attachable.getCopyOfFilterList(), hasSize(1));
        assertThat(attachable.getCopyOfFilterList(), contains(secondMock));
    }
}
