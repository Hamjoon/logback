package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link UnsynchronizedAppenderBase#clearAllFilters()}.
 */
public class UnsynchronizedAppenderBase_clearAllFilters_9_STest {

    @Test
    public void testClearAllFilters() {
        // Create a concrete instance of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<String> appender = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op for testing
            }
        };

        // Verify that the filter list is initially empty
        assertThat(appender.getCopyOfAttachedFiltersList(), Matchers.empty());

        // Add two mock filters
        @SuppressWarnings("unchecked")
        Filter<String> filter1 = (Filter<String>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> filter2 = (Filter<String>) Mockito.mock(Filter.class);

        // Configure mocks to return NEUTRAL (not strictly required for this test)
        Mockito.when(filter1.decide(Mockito.any())).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(filter2.decide(Mockito.any())).thenReturn(FilterReply.NEUTRAL);

        appender.addFilter(filter1);
        appender.addFilter(filter2);

        // After adding, the list should contain exactly the two filters
        assertThat(appender.getCopyOfAttachedFiltersList(), Matchers.hasSize(2));
        assertTrue(appender.getCopyOfAttachedFiltersList().contains(filter1));
        assertTrue(appender.getCopyOfAttachedFiltersList().contains(filter2));

        // Now clear all filters
        appender.clearAllFilters();

        // The filter list must be empty again
        assertThat(appender.getCopyOfAttachedFiltersList(), Matchers.empty());
    }
}
