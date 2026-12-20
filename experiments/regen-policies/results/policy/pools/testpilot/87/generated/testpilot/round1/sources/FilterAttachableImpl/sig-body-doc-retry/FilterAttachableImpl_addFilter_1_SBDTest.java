package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class FilterAttachableImpl_addFilter_1_SBDTest {

    @SuppressWarnings("unchecked")
    private static <E> List<Filter<E>> getFilterList(FilterAttachableImpl<E> attachable) throws Exception {
        // The internal list is named "filterList" in the current Logback implementation.
        // Access it via reflection to avoid dependence on a specific public accessor method.
        Field field = FilterAttachableImpl.class.getDeclaredField("filterList");
        field.setAccessible(true);
        return (List<Filter<E>>) field.get(attachable);
    }

    @Test
    public void testAddFilter() throws Exception {
        // create a FilterAttachableImpl for String events
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        // first mock filter
        Filter<String> firstFilter = Mockito.mock(Filter.class);
        attachable.addFilter(firstFilter);

        // verify that the filter list now contains exactly the first filter
        List<Filter<String>> listAfterFirst = getFilterList(attachable);
        assertEquals("Filter list should contain one element after first add", 1, listAfterFirst.size());
        assertSame("The stored filter should be the same instance that was added",
                firstFilter, listAfterFirst.get(0));

        // second mock filter
        Filter<String> secondFilter = Mockito.mock(Filter.class);
        attachable.addFilter(secondFilter);

        // verify that the second filter is appended at the end
        List<Filter<String>> listAfterSecond = getFilterList(attachable);
        assertEquals("Filter list should contain two elements after second add", 2, listAfterSecond.size());
        assertSame("First filter should remain at index 0", firstFilter, listAfterSecond.get(0));
        assertSame("Second filter should be at index 1", secondFilter, listAfterSecond.get(1));
    }
}
