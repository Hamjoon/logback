package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link FilterAttachableImpl#addFilter(Filter)}.
 */
public class FilterAttachableImpl_addFilter_1_STest {

    @Test
    public void testAddFilter() {
        // Arrange: create a FilterAttachableImpl instance and a mock Filter
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Filter<Object> mockFilter = (Filter<Object>) Mockito.mock(Filter.class);

        // Act: add the mock filter
        attachable.addFilter(mockFilter);

        // Assert: the internal filter list should contain exactly the added filter
        assertThat("Filter list should contain exactly one element after addFilter",
                attachable.getCopyOfFilterList(), Matchers.hasSize(1));
        assertSame("The filter stored in the list should be the same instance that was added",
                mockFilter, attachable.getCopyOfFilterList().get(0));
    }
}
