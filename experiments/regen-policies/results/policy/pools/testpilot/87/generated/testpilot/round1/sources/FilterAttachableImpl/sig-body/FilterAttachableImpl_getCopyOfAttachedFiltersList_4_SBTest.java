package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FilterAttachableImpl_getCopyOfAttachedFiltersList_4_SBTest {

    @Test
    public void testGetCopyOfAttachedFiltersList() {
        // Arrange: create a FilterAttachableImpl and attach two mock filters
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Filter<Object> filter1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filter2 = (Filter<Object>) Mockito.mock(Filter.class);

        attachable.addFilter(filter1);
        attachable.addFilter(filter2);

        // Act: obtain a copy of the attached filters list
        List<Filter<Object>> copy1 = attachable.getCopyOfAttachedFiltersList();

        // Assert: the copy contains the same filters in the same order
        assertThat(copy1, hasSize(2));
        assertThat(copy1, contains(filter1, filter2));

        // The returned list must be a new instance (not the internal list)
        assertNotSame("Returned list should be a new copy", copy1, attachable.getCopyOfAttachedFiltersList());

        // Modify the returned list and verify it does not affect the internal state
        copy1.clear();
        assertThat("Clearing the copy must not affect the original list",
                attachable.getCopyOfAttachedFiltersList(), hasSize(2));

        // Obtain a second copy and ensure it still reflects the original filters
        List<Filter<Object>> copy2 = attachable.getCopyOfAttachedFiltersList();
        assertThat(copy2, hasSize(2));
        assertThat(copy2, contains(filter1, filter2));
    }
}
