package ch.qos.logback.core.spi;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FilterAttachableImpl_addFilter_1_STest {

    @Test
    public void testAddFilter() {
        // Create a FilterAttachableImpl instance for generic Object events
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        // Initially the attached‑filter list must be empty
        assertTrue(attachable.getCopyOfAttachedFiltersList().isEmpty());

        // Create a mock Filter instance
        @SuppressWarnings("unchecked")
        Filter<Object> mockFilter = Mockito.mock(Filter.class);

        // Add the mock filter
        attachable.addFilter(mockFilter);

        // After addition the list should contain exactly the added filter
        assertEquals(1, attachable.getCopyOfAttachedFiltersList().size());
        assertThat(attachable.getCopyOfAttachedFiltersList(), Matchers.contains(mockFilter));
    }
}
