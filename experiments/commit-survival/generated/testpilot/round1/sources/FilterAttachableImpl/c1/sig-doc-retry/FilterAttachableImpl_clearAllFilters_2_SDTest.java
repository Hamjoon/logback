package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FilterAttachableImpl#clearAllFilters()}.
 *
 * The original test used {@code getCopyOfAttachedFilters()}, a method that is not
 * present in the version of Logback used for the kata.  In this version the
 * public accessor is named {@code getCopyOfAttachedFiltersList()}.  The test
 * has been updated to use that method while preserving the original intent.
 */
public class FilterAttachableImpl_clearAllFilters_2_SDTest {

    @Test
    public void testClearAllFilters() {
        // Create a FilterAttachableImpl for a generic Object type
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        // Add two mock filters
        Filter<Object> filter1 = Mockito.mock(Filter.class);
        Filter<Object> filter2 = Mockito.mock(Filter.class);
        attachable.addFilter(filter1);
        attachable.addFilter(filter2);

        // Verify that the filters are attached
        assertEquals("Two filters should be attached before clearing", 2,
                attachable.getCopyOfAttachedFiltersList().size());

        // Clear all filters
        attachable.clearAllFilters();

        // After clearing, the attached filter list must be empty
        assertTrue("Filter list should be empty after clearAllFilters()", 
                attachable.getCopyOfAttachedFiltersList().isEmpty());

        // Adding a new filter after clearing should work normally
        Filter<Object> filter3 = Mockito.mock(Filter.class);
        attachable.addFilter(filter3);
        assertEquals("One filter should be attached after adding post‑clear", 1,
                attachable.getCopyOfAttachedFiltersList().size());
        assertSame("The attached filter should be the one just added", filter3,
                attachable.getCopyOfAttachedFiltersList().get(0));
    }
}
