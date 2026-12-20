package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import org.mockito.Mockito;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

/**
 * Tests for {@link FilterAttachableImpl#getCopyOfAttachedFiltersList()}.
 */
public class FilterAttachableImpl_getCopyOfAttachedFiltersList_4_STest {

    @Test
    public void testGetCopyOfAttachedFiltersList() {
        // Create a FilterAttachableImpl instance for a generic Object event type
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        // Mock two distinct Filter instances
        @SuppressWarnings("unchecked")
        Filter<Object> filterA = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filterB = (Filter<Object>) Mockito.mock(Filter.class);

        // Attach the filters
        attachable.addFilter(filterA);
        attachable.addFilter(filterB);

        // First copy – should contain both filters in insertion order
        List<Filter<Object>> copy1 = attachable.getCopyOfAttachedFiltersList();
        assertEquals("First copy should contain two filters", 2, copy1.size());
        assertThat(copy1, Matchers.contains(filterA, filterB));

        // A second call must return a *new* list instance (i.e., a true copy)
        List<Filter<Object>> copy2 = attachable.getCopyOfAttachedFiltersList();
        assertNotSame("Each call should return a distinct list instance", copy1, copy2);
        assertEquals("Second copy should also contain two filters", 2, copy2.size());
        assertThat(copy2, Matchers.contains(filterA, filterB));

        // Mutating the first copy must not affect the internal state of the attachable
        copy1.remove(filterA);
        assertEquals("Mutated copy should now have one element", 1, copy1.size());

        // A fresh copy after the mutation should still reflect the original two filters
        List<Filter<Object>> copyAfterMutation = attachable.getCopyOfAttachedFiltersList();
        assertEquals("Internal list must remain unchanged after external mutation", 2, copyAfterMutation.size());
        assertThat(copyAfterMutation, Matchers.contains(filterA, filterB));
    }
}
