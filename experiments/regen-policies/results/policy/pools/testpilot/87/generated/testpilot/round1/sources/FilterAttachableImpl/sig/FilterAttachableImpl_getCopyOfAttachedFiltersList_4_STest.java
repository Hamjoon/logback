package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import org.mockito.Mockito;
import java.util.List;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class FilterAttachableImpl_getCopyOfAttachedFiltersList_4_STest {

    @Test
    public void testGetCopyOfAttachedFiltersList() {
        // Create a FilterAttachableImpl instance for a generic type (Object)
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        // Create two mock filters
        @SuppressWarnings("unchecked")
        Filter<Object> filter1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filter2 = (Filter<Object>) Mockito.mock(Filter.class);

        // Attach the filters
        attachable.addFilter(filter1);
        attachable.addFilter(filter2);

        // Retrieve a copy of the attached filters list
        List<Filter<Object>> copy = attachable.getCopyOfAttachedFiltersList();

        // Verify that the copy contains both filters in the correct order
        assertEquals(2, copy.size());
        assertThat(copy, Matchers.contains(filter1, filter2));

        // Verify that each call returns a new list instance (i.e., a copy)
        List<Filter<Object>> anotherCopy = attachable.getCopyOfAttachedFiltersList();
        assertNotSame(copy, anotherCopy);

        // Mutate the first copy and ensure it does not affect the internal state
        copy.remove(filter1);
        assertEquals(1, copy.size()); // the mutated copy now has one element

        // A fresh copy should still contain both original filters
        List<Filter<Object>> freshCopy = attachable.getCopyOfAttachedFiltersList();
        assertEquals(2, freshCopy.size());
        assertThat(freshCopy, Matchers.contains(filter1, filter2));
    }
}
