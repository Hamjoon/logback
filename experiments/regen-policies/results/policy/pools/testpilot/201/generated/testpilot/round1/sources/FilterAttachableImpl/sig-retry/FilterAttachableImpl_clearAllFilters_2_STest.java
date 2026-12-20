package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FilterAttachableImpl_clearAllFilters_2_STest {

    /**
     * Retrieves a copy of the filters attached to the given {@link FilterAttachableImpl}
     * using reflection. This works regardless of the visibility of the underlying
     * collection in the Logback implementation.
     */
    @SuppressWarnings("unchecked")
    private static List<Filter<Object>> getAttachedFilters(FilterAttachableImpl<Object> attachable) {
        try {
            Field field = FilterAttachableImpl.class.getDeclaredField("attachedFilters");
            field.setAccessible(true);
            List<Filter<Object>> internal = (List<Filter<Object>>) field.get(attachable);
            // Return a defensive copy so the test cannot modify the internal state.
            return new ArrayList<>(internal);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access attachedFilters field", e);
        }
    }

    @Test
    public void testClearAllFilters() {
        // Create the object under test
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        // Create two mock filters and attach them
        @SuppressWarnings("unchecked")
        Filter<Object> filter1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filter2 = (Filter<Object>) Mockito.mock(Filter.class);

        attachable.addFilter(filter1);
        attachable.addFilter(filter2);

        // Verify that the filters are indeed attached
        List<Filter<Object>> beforeClear = getAttachedFilters(attachable);
        assertThat("Two filters should be attached before clearing", beforeClear, hasSize(2));
        assertThat(beforeClear, containsInAnyOrder(filter1, filter2));

        // Clear all filters
        attachable.clearAllFilters();

        // Verify that the internal list is now empty
        List<Filter<Object>> afterClear = getAttachedFilters(attachable);
        assertThat("No filters should remain after clearAllFilters()", afterClear, empty());

        // Adding a new filter after clearing should work normally
        @SuppressWarnings("unchecked")
        Filter<Object> filter3 = (Filter<Object>) Mockito.mock(Filter.class);
        attachable.addFilter(filter3);
        List<Filter<Object>> afterAdd = getAttachedFilters(attachable);
        assertThat(afterAdd, hasSize(1));
        assertThat(afterAdd, contains(filter3));
    }
}
