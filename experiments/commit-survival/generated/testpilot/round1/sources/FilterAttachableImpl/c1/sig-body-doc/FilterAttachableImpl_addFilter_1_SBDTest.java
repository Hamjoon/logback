package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.List;

/**
 * Tests for {@link FilterAttachableImpl#addFilter(Filter)}.
 */
public class FilterAttachableImpl_addFilter_1_SBDTest {

    @Test
    public void testAddFilter() {
        // Arrange: create a FilterAttachableImpl instance for a generic type (Object)
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        // Verify the filter list is initially empty
        List<Filter<Object>> before = attachable.getCopyOfFilterList();
        assertTrue("Filter list should be empty before adding", before.isEmpty());

        // Create a mock Filter
        @SuppressWarnings("unchecked")
        Filter<Object> mockFilter = (Filter<Object>) Mockito.mock(Filter.class);

        // Act: add the mock filter
        attachable.addFilter(mockFilter);

        // Assert: the filter list now contains exactly the added filter
        List<Filter<Object>> after = attachable.getCopyOfFilterList();
        assertThat("Filter list should contain exactly one element after add",
                after, Matchers.hasSize(1));
        assertSame("The filter in the list should be the same instance that was added",
                mockFilter, after.get(0));
    }
}
