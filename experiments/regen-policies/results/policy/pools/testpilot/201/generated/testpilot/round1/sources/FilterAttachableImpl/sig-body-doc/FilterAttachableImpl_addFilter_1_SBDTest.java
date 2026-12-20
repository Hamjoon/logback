package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class FilterAttachableImpl_addFilter_1_SBDTest {

    @Test
    public void testAddFilter() {
        // Arrange: create a FilterAttachableImpl for String events and two mock filters
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Filter<String> firstFilter = Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> secondFilter = Mockito.mock(Filter.class);

        // Act: add the first filter, then the second filter
        attachable.addFilter(firstFilter);
        attachable.addFilter(secondFilter);

        // Assert: the internal filter list should contain both filters in insertion order
        List<Filter<String>> attachedFilters = attachable.getCopyOfAttachedFiltersList();

        assertEquals("There should be exactly two filters attached", 2, attachedFilters.size());
        assertSame("The first filter should be the one added first", firstFilter, attachedFilters.get(0));
        assertSame("The second filter should be the one added second", secondFilter, attachedFilters.get(1));
    }
}
