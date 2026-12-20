package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class FilterAttachableImpl_getCopyOfAttachedFiltersList_4_SBTest {

    @Test
    public void testGetCopyOfAttachedFiltersList() {
        // Arrange: create a FilterAttachableImpl and attach two mock filters
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Filter<Object> filterA = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filterB = (Filter<Object>) Mockito.mock(Filter.class);
        attachable.addFilter(filterA);
        attachable.addFilter(filterB);

        // Act: obtain a copy of the attached filters list
        List<Filter<Object>> copy = attachable.getCopyOfAttachedFiltersList();

        // Assert: the copy contains the same filters in the same order
        assertEquals("Copy should contain exactly two filters", 2, copy.size());
        assertSame("First filter should be filterA", filterA, copy.get(0));
        assertSame("Second filter should be filterB", filterB, copy.get(1));

        // Assert: the returned list is a new instance (not the internal list)
        List<Filter<Object>> secondCopy = attachable.getCopyOfAttachedFiltersList();
        assertNotSame("Each call should return a new list instance", copy, secondCopy);

        // Act: modify the first copy
        copy.remove(0);

        // Assert: modifications to the copy must not affect the internal state
        List<Filter<Object>> afterModification = attachable.getCopyOfAttachedFiltersList();
        assertEquals("Internal list should still contain two filters", 2, afterModification.size());
        assertSame("First filter should still be filterA", filterA, afterModification.get(0));
        assertSame("Second filter should still be filterB", filterB, afterModification.get(1));
    }
}
