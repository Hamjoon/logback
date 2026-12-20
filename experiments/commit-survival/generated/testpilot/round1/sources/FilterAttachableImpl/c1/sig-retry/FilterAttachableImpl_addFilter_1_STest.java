package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import org.mockito.Mockito;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link FilterAttachableImpl#addFilter(Filter)}.
 */
public class FilterAttachableImpl_addFilter_1_STest {

    @Test
    public void testAddFilter() {
        // Create a concrete instance of the generic class
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        // Initially the filter list must be empty
        List<Filter<String>> initialList = attachable.getCopyOfAttachedFiltersList();
        assertTrue("Filter list should be empty before any add", initialList.isEmpty());

        // Add a mock filter and verify it is stored
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = (Filter<String>) Mockito.mock(Filter.class);
        attachable.addFilter(mockFilter);

        List<Filter<String>> afterAdd = attachable.getCopyOfAttachedFiltersList();
        assertThat("Filter list should contain exactly one element after add", afterAdd, hasSize(1));
        assertSame("The stored filter should be the same instance that was added", mockFilter, afterAdd.get(0));

        // Adding a null filter – the current implementation adds a null entry,
        // so we verify that the list now contains the original filter followed by a null.
        attachable.addFilter(null);
        List<Filter<String>> afterNull = attachable.getCopyOfAttachedFiltersList();
        assertThat("Filter list size must increase when a null filter is added", afterNull, hasSize(2));
        assertSame("The first element must still be the original mock filter", mockFilter, afterNull.get(0));
        assertNull("The second element must be null (the filter that was added)", afterNull.get(1));
    }
}
