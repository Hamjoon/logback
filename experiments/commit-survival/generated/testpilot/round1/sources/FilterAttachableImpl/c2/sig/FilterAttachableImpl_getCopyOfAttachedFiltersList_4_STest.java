package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.List;

/**
 * Tests for {@link FilterAttachableImpl#getCopyOfAttachedFiltersList()}.
 */
public class FilterAttachableImpl_getCopyOfAttachedFiltersList_4_STest {

    @Test
    public void testGetCopyOfAttachedFiltersList() {
        // Arrange: create a concrete instance and two mock filters
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Filter<Object> filter1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filter2 = (Filter<Object>) Mockito.mock(Filter.class);

        // Act: add filters and obtain a copy of the attached list
        attachable.addFilter(filter1);
        attachable.addFilter(filter2);
        List<Filter<Object>> firstCopy = attachable.getCopyOfAttachedFiltersList();

        // Assert: the copy contains exactly the added filters
        assertEquals("Copy should contain two filters", 2, firstCopy.size());
        assertThat(firstCopy, Matchers.containsInAnyOrder(filter1, filter2));

        // Assert: the returned list is a separate instance (not the internal list)
        assertNotSame("Returned list must be a new copy", firstCopy,
                attachable.getCopyOfAttachedFiltersList());

        // Act: mutate the returned list
        firstCopy.remove(filter1);

        // Assert: mutation does not affect the internal state of the attachable
        List<Filter<Object>> secondCopy = attachable.getCopyOfAttachedFiltersList();
        assertEquals("Internal list should remain unchanged after external mutation", 2, secondCopy.size());
        assertThat(secondCopy, Matchers.containsInAnyOrder(filter1, filter2));
    }
}
