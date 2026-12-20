package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@link UnsynchronizedAppenderBase#clearAllFilters()} method.
 */
public class UnsynchronizedAppenderBase_clearAllFilters_9_SBTest {

    @Test
    public void testClearAllFilters() {
        // Create a concrete instance of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<Object> appender = new UnsynchronizedAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }
        };

        // Verify that the filter list is initially empty
        assertThat(appender.getCopyOfAttachedFiltersList(), Matchers.empty());

        // Add a mock filter
        @SuppressWarnings("unchecked")
        Filter<Object> mockFilter = (Filter<Object>) Mockito.mock(Filter.class);
        Mockito.when(mockFilter.decide(Mockito.any())).thenReturn(FilterReply.NEUTRAL);
        appender.addFilter(mockFilter);

        // After adding, the list should contain exactly one filter
        assertThat(appender.getCopyOfAttachedFiltersList(), Matchers.hasSize(1));
        assertSame("The stored filter should be the one we added", mockFilter,
                appender.getCopyOfAttachedFiltersList().get(0));

        // Invoke the method under test
        appender.clearAllFilters();

        // The filter list must be empty again
        assertThat(appender.getCopyOfAttachedFiltersList(), Matchers.empty());
    }
}
