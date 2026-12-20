package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class FilterAttachableImpl_addFilter_1_SDTest {

    @Test
    public void testAddFilter() {
        // Create a FilterAttachableImpl instance for a generic type (Object)
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        // Create two mock filters
        Filter<Object> filter1 = Mockito.mock(Filter.class);
        Filter<Object> filter2 = Mockito.mock(Filter.class);

        // Add the first filter and verify it is stored as the only element
        attachable.addFilter(filter1);
        assertEquals("Filter list should contain exactly one element after first add", 1,
                attachable.getCopyOfAttachedFiltersList().size());
        assertSame("The stored filter should be the first mock", filter1,
                attachable.getCopyOfAttachedFiltersList().get(0));

        // Add a second filter and verify both are present in insertion order
        attachable.addFilter(filter2);
        assertEquals("Filter list should contain two elements after second add", 2,
                attachable.getCopyOfAttachedFiltersList().size());
        assertSame("First element should still be the first mock", filter1,
                attachable.getCopyOfAttachedFiltersList().get(0));
        assertSame("Second element should be the second mock", filter2,
                attachable.getCopyOfAttachedFiltersList().get(1));
    }
}
