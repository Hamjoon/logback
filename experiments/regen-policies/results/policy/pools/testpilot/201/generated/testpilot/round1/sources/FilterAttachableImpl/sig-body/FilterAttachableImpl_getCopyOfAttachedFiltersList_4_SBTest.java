package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class FilterAttachableImpl_getCopyOfAttachedFiltersList_4_SBTest {

    @Test
    public void testGetCopyOfAttachedFiltersList() {
        // Arrange: create a FilterAttachableImpl and add two mock filters
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Filter<Object> filter1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filter2 = (Filter<Object>) Mockito.mock(Filter.class);

        attachable.addFilter(filter1);
        attachable.addFilter(filter2);

        // Act: obtain a copy of the attached filters list
        List<Filter<Object>> copy1 = attachable.getCopyOfAttachedFiltersList();

        // Assert: the copy contains exactly the two filters in insertion order
        assertEquals("Copy should contain two filters", 2, copy1.size());
        assertSame("First filter should be filter1", filter1, copy1.get(0));
        assertSame("Second filter should be filter2", filter2, copy1.get(1));

        // Assert: the returned list is a new instance (modifying it must not affect the internal list)
        List<Filter<Object>> copy2 = attachable.getCopyOfAttachedFiltersList();
        assertNotSame("Each call should return a new list instance", copy1, copy2);

        // Mutate the first copy and verify the internal state is unchanged
        copy1.clear();
        List<Filter<Object>> afterClear = attachable.getCopyOfAttachedFiltersList();
        assertEquals("Internal list should still contain two filters after external clear()", 2, afterClear.size());
        assertSame("First filter after clear should still be filter1", filter1, afterClear.get(0));
        assertSame("Second filter after clear should still be filter2", filter2, afterClear.get(1));
    }
}
