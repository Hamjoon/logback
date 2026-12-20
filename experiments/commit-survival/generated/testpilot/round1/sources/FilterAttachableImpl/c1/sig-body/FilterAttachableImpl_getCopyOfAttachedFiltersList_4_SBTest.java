package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.util.List;

/**
 * Tests for {@link FilterAttachableImpl#getCopyOfAttachedFiltersList()}.
 */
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
        assertThat(copy1.get(0), sameInstance(filter1));
        assertThat(copy1.get(1), sameInstance(filter2));

        // Assert: the returned list is a new instance (not the internal list)
        List<Filter<Object>> copy2 = attachable.getCopyOfAttachedFiltersList();
        assertNotSame("Each call should return a new list instance", copy1, copy2);

        // Act: modify the first copy and verify the internal list is unaffected
        copy1.clear();

        // The internal list should still contain the two filters
        List<Filter<Object>> afterModification = attachable.getCopyOfAttachedFiltersList();
        assertThat(afterModification, hasSize(2));
        assertThat(afterModification, contains(filter1, filter2));
    }
}
