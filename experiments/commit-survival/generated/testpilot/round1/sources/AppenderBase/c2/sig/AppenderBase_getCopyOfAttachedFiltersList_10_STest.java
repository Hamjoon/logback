package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.List;

/**
 * Tests for {@link AppenderBase#getCopyOfAttachedFiltersList()}.
 */
public class AppenderBase_getCopyOfAttachedFiltersList_10_STest {

    @Test
    public void testGetCopyOfAttachedFiltersList() {
        // Create a concrete AppenderBase instance for String events.
        AppenderBase<String> appender = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No-op for this test.
            }
        };

        // Initially the list should be empty.
        List<Filter<String>> initialList = appender.getCopyOfAttachedFiltersList();
        assertTrue("Initial filter list should be empty", initialList.isEmpty());

        // Create a mock filter and attach it.
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = (Filter<String>) Mockito.mock(Filter.class);
        appender.addFilter(mockFilter);

        // Retrieve the copy after adding a filter.
        List<Filter<String>> copy1 = appender.getCopyOfAttachedFiltersList();
        assertEquals("Copy should contain exactly one filter", 1, copy1.size());
        assertSame("The filter in the copy should be the one we added", mockFilter, copy1.get(0));

        // Verify that the returned list is a copy (different instance) from the internal list.
        List<Filter<String>> copy2 = appender.getCopyOfAttachedFiltersList();
        assertNotSame("Each call should return a new list instance", copy1, copy2);
        assertEquals("Both copies should report the same size", copy1.size(), copy2.size());

        // Mutate the first copy and ensure the internal state is unchanged.
        copy1.clear();
        assertTrue("Clearing the copy must not affect the internal list", copy1.isEmpty());

        // A fresh call must still see the original filter.
        List<Filter<String>> afterMutation = appender.getCopyOfAttachedFiltersList();
        assertEquals("Internal list should still contain the filter after external mutation", 1, afterMutation.size());
        assertSame("Filter should still be the same instance", mockFilter, afterMutation.get(0));
    }
}
