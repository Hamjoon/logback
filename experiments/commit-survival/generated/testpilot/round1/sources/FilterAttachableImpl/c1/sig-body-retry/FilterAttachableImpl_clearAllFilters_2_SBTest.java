package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link FilterAttachableImpl#clearAllFilters()}.
 *
 * The original test used {@code getCopyOfFilterList()}, which is not part of the
 * public API in the version of Logback under test.  To keep the test robust we
 * inspect the internal {@code filterList} field via reflection.  This allows us
 * to verify the number of attached filters without relying on non‑public
 * methods.
 */
public class FilterAttachableImpl_clearAllFilters_2_SBTest {

    /**
     * Returns the current number of filters attached to the given {@code attachable}
     * instance by reading its private {@code filterList} field via reflection.
     */
    private static int getFilterCount(FilterAttachableImpl<?> attachable) {
        try {
            Field f = FilterAttachableImpl.class.getDeclaredField("filterList");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<Filter<?>> list = (List<Filter<?>>) f.get(attachable);
            return list == null ? 0 : list.size();
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access filter list via reflection", e);
        }
    }

    @Test
    public void testClearAllFilters() {
        // Arrange: create a FilterAttachableImpl and add a couple of mock filters.
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Filter<Object> filter1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filter2 = (Filter<Object>) Mockito.mock(Filter.class);

        attachable.addFilter(filter1);
        attachable.addFilter(filter2);

        // Pre‑condition: the internal filter list should contain the two filters.
        int beforeClear = getFilterCount(attachable);
        assertEquals("Pre‑condition failed: expected 2 filters before clear", 2, beforeClear);

        // Act: clear all filters.
        attachable.clearAllFilters();

        // Assert: the filter list must be empty after the clear operation.
        int afterClear = getFilterCount(attachable);
        assertEquals("Filter list should be empty after clearAllFilters()", 0, afterClear);

        // Additionally, ensure that the object can accept new filters after being cleared.
        attachable.addFilter(filter1);
        int afterAdd = getFilterCount(attachable);
        assertEquals("Should be able to add a filter after clearing", 1, afterAdd);
    }
}
