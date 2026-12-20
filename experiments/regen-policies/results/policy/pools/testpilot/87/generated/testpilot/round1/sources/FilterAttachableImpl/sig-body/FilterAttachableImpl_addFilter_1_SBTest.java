package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link FilterAttachableImpl#addFilter(Filter)}.
 */
public class FilterAttachableImpl_addFilter_1_SBTest {

    @Test
    public void testAddFilter() {
        // Arrange: create a FilterAttachableImpl for String events and a mock filter.
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = (Filter<String>) Mockito.mock(Filter.class);

        // Pre‑condition: the internal filter list should be empty.
        assertThat(attachable.getCopyOfAttachedFiltersList(), is(empty()));

        // Act: add the mock filter.
        attachable.addFilter(mockFilter);

        // Assert: the filter list now contains exactly the added filter.
        assertThat(attachable.getCopyOfAttachedFiltersList(), hasSize(1));
        assertThat(attachable.getCopyOfAttachedFiltersList().get(0), is(sameInstance(mockFilter)));
    }
}
