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
public class UnsynchronizedAppenderBase_addFilter_8_STest {

    @Test
    public void testAddFilter() {
        // Create a minimal concrete appender (append is a no‑op)
        UnsynchronizedAppenderBase<String> appender = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op
            }
        };

        // 1. Adding a non‑null filter should store it in the internal filter list
        @SuppressWarnings("unchecked")
        Filter<String> filter = (Filter<String>) Mockito.mock(Filter.class);
        appender.addFilter(filter);
        assertThat("Filter list should contain the added filter",
                appender.getCopyOfAttachedFiltersList(),
                Matchers.contains(filter));

        // 2. Adding a null filter must NOT change the filter list (the method
        //    silently ignores nulls – it does not throw an exception)
        appender.addFilter(null);
        assertThat("Filter list should remain unchanged after adding null",
                appender.getCopyOfAttachedFiltersList(),
                Matchers.contains(filter));
        assertEquals("Filter list size should still be 1 after adding null",
                1, appender.getCopyOfAttachedFiltersList().size());
    }
}
