package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class FilterAttachableImpl_addFilter_1_SBDTest {

    @Test
    public void testAddFilter() {
        // create a FilterAttachableImpl for String events
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        // first mock filter
        @SuppressWarnings("unchecked")
        Filter<String> firstFilter = Mockito.mock(Filter.class);
        attachable.addFilter(firstFilter);

        // verify that the filter list now contains exactly the first filter
        assertEquals("Filter list should contain one element after first add", 1,
                attachable.getCopyOfFilterList().size());
        assertSame("The stored filter should be the same instance that was added",
                firstFilter, attachable.getCopyOfFilterList().get(0));

        // second mock filter
        @SuppressWarnings("unchecked")
        Filter<String> secondFilter = Mockito.mock(Filter.class);
        attachable.addFilter(secondFilter);

        // verify that the second filter is appended at the end
        assertEquals("Filter list should contain two elements after second add", 2,
                attachable.getCopyOfFilterList().size());
        assertSame("First filter should remain at index 0", firstFilter,
                attachable.getCopyOfFilterList().get(0));
        assertSame("Second filter should be at index 1", secondFilter,
                attachable.getCopyOfFilterList().get(1));
    }
}
