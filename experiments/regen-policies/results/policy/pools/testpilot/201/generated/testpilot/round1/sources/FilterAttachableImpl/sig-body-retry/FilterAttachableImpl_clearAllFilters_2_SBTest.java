package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link FilterAttachableImpl#clearAllFilters()}.
 */
public class FilterAttachableImpl_clearAllFilters_2_SBTest {

    /**
     * Retrieves a copy of the internal filter list from {@link FilterAttachableImpl}
     * using reflection. This avoids a direct dependency on a non‑existent
     * {@code getCopyOfFilterList()} method.
     */
    private static <E> List<Filter<E>> getFilters(FilterAttachableImpl<E> attachable) {
        try {
            Field field = FilterAttachableImpl.class.getDeclaredField("filterList");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<Filter<E>> internal = (List<Filter<E>>) field.get(attachable);
            // Return a defensive copy so the test cannot mutate the internal state.
            return new ArrayList<>(internal);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access filter list via reflection", e);
        }
    }

    @Test
    public void testClearAllFilters() {
        // Create a FilterAttachableImpl instance for a generic Object type
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        // Verify the filter list starts empty
        assertThat(getFilters(attachable), is(empty()));

        // Add a mock filter
        @SuppressWarnings("unchecked")
        Filter<Object> mockFilter = (Filter<Object>) Mockito.mock(Filter.class);
        attachable.addFilter(mockFilter);

        // The list should now contain exactly one filter
        assertThat(getFilters(attachable), hasSize(1));
        assertThat(getFilters(attachable), contains(mockFilter));

        // Clear all filters
        attachable.clearAllFilters();

        // After clearing, the list must be empty again
        assertThat(getFilters(attachable), is(empty()));

        // Adding another filter after clearing should work normally
        @SuppressWarnings("unchecked")
        Filter<Object> secondMock = (Filter<Object>) Mockito.mock(Filter.class);
        attachable.addFilter(secondMock);
        assertThat(getFilters(attachable), hasSize(1));
        assertThat(getFilters(attachable), contains(secondMock));
    }
}
