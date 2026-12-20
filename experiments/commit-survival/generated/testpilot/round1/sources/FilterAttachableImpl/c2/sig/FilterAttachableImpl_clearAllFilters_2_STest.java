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
public class FilterAttachableImpl_clearAllFilters_2_STest {

    @Test
    public void testClearAllFilters() {
        // Create a FilterAttachableImpl instance for a generic Object type
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        // Initially there should be no filters attached
        assertThat(attachable.getCopyOfAttachedFiltersList(), is(empty()));

        // Create two mock filters
        @SuppressWarnings("unchecked")
        Filter<Object> filter1 = Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filter2 = Mockito.mock(Filter.class);

        // Attach the filters
        attachable.addFilter(filter1);
        attachable.addFilter(filter2);

        // Verify that both filters are present
        assertThat(attachable.getCopyOfAttachedFiltersList(), hasSize(2));
        assertThat(attachable.getCopyOfAttachedFiltersList(), containsInAnyOrder(filter1, filter2));

        // Clear all filters
        attachable.clearAllFilters();

        // After clearing, the list should be empty again
        assertThat(attachable.getCopyOfAttachedFiltersList(), is(empty()));

        // Adding a new filter after clearing should work normally
        Filter<Object> filter3 = Mockito.mock(Filter.class);
        attachable.addFilter(filter3);
        assertThat(attachable.getCopyOfAttachedFiltersList(), hasSize(1));
        assertThat(attachable.getCopyOfAttachedFiltersList().get(0), is(filter3));
    }
}
