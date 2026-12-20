package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link FilterAttachableImpl#clearAllFilters()}.
 */
public class FilterAttachableImpl_clearAllFilters_2_SBTest {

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

        // Pre‑condition: the internal filter list should contain the two filters we added.
        assertThat("filters should be present before clearing",
                attachable.getCopyOfFilterList(), Matchers.hasSize(2));

        // Act: clear all filters.
        attachable.clearAllFilters();

        // Assert: the filter list must now be empty.
        assertThat("filters should be removed after clearAllFilters()",
                attachable.getCopyOfFilterList(), Matchers.empty());
    }
}
