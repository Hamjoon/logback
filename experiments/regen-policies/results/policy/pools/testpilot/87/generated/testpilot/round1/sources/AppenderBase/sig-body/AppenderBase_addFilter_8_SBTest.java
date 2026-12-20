package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@code addFilter(Filter<E>)} method of {@link AppenderBase}.
 */
public class AppenderBase_addFilter_8_SBTest {

    @Test
    public void testAddFilter() {
        // Create a minimal concrete AppenderBase instance.
        AppenderBase<String> appender = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op for testing.
            }
        };

        // Initially the appender should have no attached filters.
        assertTrue("Filter list should be empty before adding any filter",
                appender.getCopyOfAttachedFiltersList().isEmpty());

        // First mock filter.
        @SuppressWarnings("unchecked")
        Filter<String> filter1 = Mockito.mock(Filter.class);
        appender.addFilter(filter1);

        // Verify that the filter was added.
        assertThat("Filter list should contain the first filter",
                appender.getCopyOfAttachedFiltersList(), Matchers.hasItem(filter1));
        assertEquals("Filter list size should be 1 after adding one filter",
                1, appender.getCopyOfAttachedFiltersList().size());

        // Second mock filter.
        @SuppressWarnings("unchecked")
        Filter<String> filter2 = Mockito.mock(Filter.class);
        appender.addFilter(filter2);

        // Verify that both filters are present and order is preserved.
        assertThat("Filter list should contain both filters",
                appender.getCopyOfAttachedFiltersList(), Matchers.hasItems(filter1, filter2));
        assertEquals("Filter list size should be 2 after adding a second filter",
                2, appender.getCopyOfAttachedFiltersList().size());
    }
}
