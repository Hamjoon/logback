package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link UnsynchronizedAppenderBase#addFilter(Filter)}.
 */
public class UnsynchronizedAppenderBase_addFilter_8_SBTest {

    @Test
    public void testAddFilter() {
        // Create a minimal concrete UnsynchronizedAppenderBase instance.
        UnsynchronizedAppenderBase<String> appender = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for testing
            }
        };

        // Verify that the appender starts with no attached filters.
        assertTrue("Filter list should be empty before adding", appender.getCopyOfAttachedFiltersList().isEmpty());

        // Create a mock Filter.
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = Mockito.mock(Filter.class);

        // Add the mock filter to the appender.
        appender.addFilter(mockFilter);

        // The filter list should now contain exactly the mock filter.
        assertThat("Filter list should contain the added filter",
                appender.getCopyOfAttachedFiltersList(),
                Matchers.contains(mockFilter));
    }
}
