package ch.qos.logback.core.spi;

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
public class FilterAttachableImpl_addFilter_1_STest {

    @Test
    public void testAddFilter() {
        // Arrange: create a FilterAttachableImpl instance and a mock filter
        FilterAttachable<String> attachable = new FilterAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = (Filter<String>) Mockito.mock(Filter.class);

        // Act: add the filter
        attachable.addFilter(mockFilter);

        // Assert: the filter list should contain exactly the added filter
        List<Filter<String>> attachedFilters = attachable.getCopyOfAttachedFilters();
        assertThat("Exactly one filter should be attached", attachedFilters, Matchers.hasSize(1));
        assertSame("The attached filter should be the same instance that was added",
                mockFilter, attachedFilters.get(0));
    }
}
