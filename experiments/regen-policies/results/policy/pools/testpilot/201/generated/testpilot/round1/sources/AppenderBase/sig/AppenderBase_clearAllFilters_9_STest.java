package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderBase#clearAllFilters()}.
 */
public class AppenderBase_clearAllFilters_9_STest {

    @Test
    public void testClearAllFilters() {
        // Create a concrete AppenderBase instance (AppenderBase is abstract)
        AppenderBase<String> appender = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for the purpose of this test
            }
        };

        // Verify that the filter list is initially empty
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());

        // Add a mock filter
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = (Filter<String>) Mockito.mock(Filter.class);
        // Configure the mock to return NEUTRAL (not strictly required for this test)
        Mockito.when(mockFilter.decide(Mockito.any())).thenReturn(FilterReply.NEUTRAL);
        appender.addFilter(mockFilter);

        // Ensure the filter was added
        assertThat(appender.getCopyOfAttachedFiltersList().size(), Matchers.is(1));
        assertSame(mockFilter, appender.getCopyOfAttachedFiltersList().get(0));

        // Clear all filters
        appender.clearAllFilters();

        // After clearing, the filter list must be empty
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());

        // Adding a new filter after clearing should work again
        Filter<String> secondMock = (Filter<String>) Mockito.mock(Filter.class);
        appender.addFilter(secondMock);
        assertThat(appender.getCopyOfAttachedFiltersList().size(), Matchers.is(1));
        assertSame(secondMock, appender.getCopyOfAttachedFiltersList().get(0));
    }
}
