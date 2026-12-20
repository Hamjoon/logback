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

        // 2. Adding a null filter must throw IllegalArgumentException
        try {
            appender.addFilter(null);
            fail("addFilter(null) should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path – test passes
        }
    }
}
