package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link FilterAttachableImpl#addFilter(Filter)}.
 */
public class FilterAttachableImpl_addFilter_1_STest {

    @Test
    public void testAddFilter() throws Exception {
        // Arrange: create a FilterAttachableImpl instance and a mock Filter
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Filter<Object> mockFilter = (Filter<Object>) Mockito.mock(Filter.class);

        // Act: add the mock filter
        attachable.addFilter(mockFilter);

        // Assert: the internal filter list should contain exactly the added filter.
        // The list is a private field named "filterList" inside FilterAttachableImpl,
        // so we access it via reflection.
        Field filterListField = FilterAttachableImpl.class.getDeclaredField("filterList");
        filterListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Filter<Object>> filterList = (List<Filter<Object>>) filterListField.get(attachable);

        assertThat("Filter list should contain exactly one element after addFilter",
                filterList, Matchers.hasSize(1));
        assertSame("The filter stored in the list should be the same instance that was added",
                mockFilter, filterList.get(0));
    }
}
