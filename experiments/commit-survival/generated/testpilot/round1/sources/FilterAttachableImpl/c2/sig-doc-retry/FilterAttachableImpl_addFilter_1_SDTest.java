package ch.qos.logback.core.spi;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.List;

/**
 * Tests for {@link FilterAttachableImpl#addFilter(Filter)}.
 */
public class FilterAttachableImpl_addFilter_1_SDTest {

    @Test
    public void testAddFilter() {
        // Use a concrete subclass of FilterAttachableImpl (AppenderBase) to obtain an instance.
        AppenderBase<Object> attachable = new AppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No-op for test purposes
            }
        };

        // Initially the filter list must be empty
        List<Filter<Object>> initialList = attachable.getCopyOfAttachedFiltersList();
        assertTrue("Filter list should be empty before adding any filter", initialList.isEmpty());

        // Create two mock filters
        @SuppressWarnings("unchecked")
        Filter<Object> filter1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filter2 = (Filter<Object>) Mockito.mock(Filter.class);

        // Add first filter and verify list state
        attachable.addFilter(filter1);
        List<Filter<Object>> afterFirstAdd = attachable.getCopyOfAttachedFiltersList();
        assertThat(afterFirstAdd, Matchers.hasSize(1));
        assertSame("First filter should be at index 0", filter1, afterFirstAdd.get(0));

        // Add second filter and verify order is preserved (append at the end)
        attachable.addFilter(filter2);
        List<Filter<Object>> afterSecondAdd = attachable.getCopyOfAttachedFiltersList();
        assertThat(afterSecondAdd, Matchers.hasSize(2));
        assertSame("First filter should still be at index 0", filter1, afterSecondAdd.get(0));
        assertSame("Second filter should be appended at index 1", filter2, afterSecondAdd.get(1));
    }
}
