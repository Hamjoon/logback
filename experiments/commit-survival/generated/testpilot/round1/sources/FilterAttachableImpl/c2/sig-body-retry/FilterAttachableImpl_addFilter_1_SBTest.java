package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class FilterAttachableImpl_addFilter_1_SBTest {

    @Test
    public void testAddFilter() {
        // Arrange: create a FilterAttachableImpl for a concrete type (String)
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        // Create a mock Filter instance
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = mock(Filter.class);

        // Act: add the filter
        attachable.addFilter(mockFilter);

        // Assert: the internal filter list should contain exactly the added filter
        List<Filter<String>> filters = attachable.getCopyOfAttachedFiltersList();
        assertThat("Filter list size after addFilter", filters, hasSize(1));
        assertThat("The filter added should be present in the list", filters, contains(mockFilter));
    }
}
