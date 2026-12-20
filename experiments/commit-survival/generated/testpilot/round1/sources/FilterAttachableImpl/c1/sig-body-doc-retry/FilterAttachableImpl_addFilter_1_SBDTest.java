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
 *
 * The original test used {@code getCopyOfFilterList()}, which is not present in the
 * version of {@code FilterAttachableImpl} used for this kata.  To keep the test
 * meaningful we retrieve the internal filter list via reflection.
 */
public class FilterAttachableImpl_addFilter_1_SBDTest {

    @SuppressWarnings("unchecked")
    private static List<Filter<Object>> getInternalFilterList(FilterAttachableImpl<Object> attachable)
            throws Exception {
        Field field = FilterAttachableImpl.class.getDeclaredField("filterList");
        field.setAccessible(true);
        return (List<Filter<Object>>) field.get(attachable);
    }

    @Test
    public void testAddFilter() throws Exception {
        // Arrange: create a FilterAttachableImpl instance for a generic type (Object)
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        // Verify the filter list is initially empty
        List<Filter<Object>> before = getInternalFilterList(attachable);
        assertTrue("Filter list should be empty before adding", before.isEmpty());

        // Create a mock Filter
        Filter<Object> mockFilter = (Filter<Object>) Mockito.mock(Filter.class);

        // Act: add the mock filter
        attachable.addFilter(mockFilter);

        // Assert: the filter list now contains exactly the added filter
        List<Filter<Object>> after = getInternalFilterList(attachable);
        assertThat("Filter list should contain exactly one element after add",
                after, Matchers.hasSize(1));
        assertSame("The filter in the list should be the same instance that was added",
                mockFilter, after.get(0));
    }
}
