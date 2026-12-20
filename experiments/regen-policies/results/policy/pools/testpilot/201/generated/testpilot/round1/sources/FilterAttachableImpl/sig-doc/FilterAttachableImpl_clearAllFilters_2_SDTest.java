package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link FilterAttachableImpl#clearAllFilters()}.
 */
public class FilterAttachableImpl_clearAllFilters_2_SDTest {

    @Test
    public void testClearAllFilters() {
        // Create a FilterAttachableImpl for a generic type (Object)
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        // Add two mock filters
        Filter<Object> filter1 = Mockito.mock(Filter.class);
        Filter<Object> filter2 = Mockito.mock(Filter.class);
        attachable.addFilter(filter1);
        attachable.addFilter(filter2);

        // Verify that the filters were added
        assertEquals("Two filters should be attached before clearing", 2,
                attachable.getCopyOfAttachedFiltersList().size());

        // Clear all filters
        attachable.clearAllFilters();

        // After clearing, the filter list must be empty
        assertTrue("Filter list should be empty after clearAllFilters()", 
                attachable.getCopyOfAttachedFiltersList().isEmpty());

        // The underlying list implementation should still be a COWArrayList (non‑null)
        assertThat("Underlying list should be a COWArrayList after clearing",
                attachable.getCopyOfAttachedFiltersList(), Matchers.instanceOf(COWArrayList.class));
    }
}
