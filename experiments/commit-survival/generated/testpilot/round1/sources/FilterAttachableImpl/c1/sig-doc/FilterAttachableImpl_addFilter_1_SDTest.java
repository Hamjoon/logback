package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertSame;

/**
 * Tests for {@link FilterAttachableImpl#addFilter(Filter)}.
 */
public class FilterAttachableImpl_addFilter_1_SDTest {

    @Test
    public void testAddFilter() {
        // Arrange: create a FilterAttachableImpl instance and a mock Filter
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Filter<Object> mockFilter = (Filter<Object>) Mockito.mock(Filter.class);

        // Act: add the mock filter
        attachable.addFilter(mockFilter);

        // Assert: the filter list should contain exactly the added filter in the correct order
        List<Filter<Object>> attachedFilters = attachable.getCopyOfAttachedFiltersList();
        assertThat("Exactly one filter should be attached", attachedFilters, hasSize(1));
        assertSame("The attached filter should be the same instance that was added", mockFilter, attachedFilters.get(0));

        // Verify that the filter's start() method was invoked by addFilter
        Mockito.verify(mockFilter).start();
    }
}
