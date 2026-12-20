package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FilterAttachableImpl_addFilter_1_SDTest {

    @Test
    public void testAddFilter() {
        // Create a FilterAttachableImpl for a concrete type (String)
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        // Verify the filter list starts empty
        assertTrue("Filter list should be empty initially",
                attachable.getCopyOfAttachedFiltersList().isEmpty());

        // Create two mock filters
        @SuppressWarnings("unchecked")
        Filter<String> filter1 = (Filter<String>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> filter2 = (Filter<String>) Mockito.mock(Filter.class);

        // Add the first filter and verify it is appended
        attachable.addFilter(filter1);
        List<Filter<String>> afterFirstAdd = attachable.getCopyOfAttachedFiltersList();
        assertThat("After adding first filter, list should contain exactly that filter",
                afterFirstAdd, contains(filter1));

        // Add the second filter and verify order is preserved (first then second)
        attachable.addFilter(filter2);
        List<Filter<String>> afterSecondAdd = attachable.getCopyOfAttachedFiltersList();
        assertThat("After adding second filter, list should contain both filters in order",
                afterSecondAdd, contains(filter1, filter2));

        // Verify that the returned list is a copy (modifying it does not affect the internal list)
        try {
            afterSecondAdd.add(Mockito.mock(Filter.class));
            fail("Returned filter list should be immutable (UnsupportedOperationException expected)");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Ensure internal list remains unchanged after attempted external modification
        List<Filter<String>> finalList = attachable.getCopyOfAttachedFiltersList();
        assertThat("Internal filter list should remain unchanged after external modification attempt",
                finalList, contains(filter1, filter2));
    }
}
