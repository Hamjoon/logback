package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.*;

public class FilterAttachableImpl_getCopyOfAttachedFiltersList_4_STest {

    @Test
    public void testGetCopyOfAttachedFiltersList() {
        // Arrange – create a FilterAttachableImpl and attach two mock filters
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Filter<String> filter1 = (Filter<String>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> filter2 = (Filter<String>) Mockito.mock(Filter.class);

        attachable.addFilter(filter1);
        attachable.addFilter(filter2);

        // Act – obtain a copy of the attached filters list
        List<Filter<String>> copy1 = attachable.getCopyOfAttachedFiltersList();

        // Assert – the copy contains the filters in the order they were added
        assertThat(copy1, contains(filter1, filter2));

        // The returned list must be a new instance each time (i.e., not the internal list)
        List<Filter<String>> copy2 = attachable.getCopyOfAttachedFiltersList();
        assertNotSame("Each call should return a fresh copy", copy1, copy2);

        // Modifying the returned copy must not affect the internal state of the attachable
        copy1.clear();
        List<Filter<String>> afterModification = attachable.getCopyOfAttachedFiltersList();
        assertEquals("Internal list should remain unchanged after external modification",
                2, afterModification.size());
        assertThat(afterModification, contains(filter1, filter2));
    }
}
