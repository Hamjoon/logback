package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link FilterAttachableImpl#clearAllFilters()}.
 */
public class FilterAttachableImpl_clearAllFilters_2_SBTest {

    @SuppressWarnings("unchecked")
    private static <T> List<Filter<T>> getFilterList(FilterAttachableImpl<T> attachable) throws Exception {
        // The internal list is named "filterList" in Logback's implementation.
        Field field = FilterAttachableImpl.class.getDeclaredField("filterList");
        field.setAccessible(true);
        return (List<Filter<T>>) field.get(attachable);
    }

    @Test
    public void testClearAllFilters() throws Exception {
        // Arrange: create a FilterAttachableImpl and add a couple of mock filters.
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();
        Filter<Object> filter1 = (Filter<Object>) Mockito.mock(Filter.class);
        Filter<Object> filter2 = (Filter<Object>) Mockito.mock(Filter.class);

        attachable.addFilter(filter1);
        attachable.addFilter(filter2);

        // Pre‑condition: the internal filter list should contain the two filters we added.
        List<Filter<Object>> beforeClear = getFilterList(attachable);
        assertThat("filters should be present before clearing", beforeClear, Matchers.hasSize(2));

        // Act: clear all filters.
        attachable.clearAllFilters();

        // Assert: the filter list must now be empty.
        List<Filter<Object>> afterClear = getFilterList(attachable);
        assertThat("filters should be removed after clearAllFilters()", afterClear, Matchers.empty());
    }
}
