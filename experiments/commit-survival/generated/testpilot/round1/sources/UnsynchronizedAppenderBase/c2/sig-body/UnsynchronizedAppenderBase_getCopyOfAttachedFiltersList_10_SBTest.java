package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class UnsynchronizedAppenderBase_getCopyOfAttachedFiltersList_10_SBTest {

    @Test
    public void testGetCopyOfAttachedFiltersList() {
        // Create a concrete instance of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<Object> appender = new UnsynchronizedAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }
        };

        // Two simple filters
        Filter<Object> filter1 = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                return FilterReply.NEUTRAL;
            }
        };
        Filter<Object> filter2 = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                return FilterReply.NEUTRAL;
            }
        };

        // Attach filters to the appender
        appender.addFilter(filter1);
        appender.addFilter(filter2);

        // Retrieve a copy of the attached filters list
        List<Filter<Object>> copy1 = appender.getCopyOfAttachedFiltersList();

        // Verify that the copy contains the filters in the order they were added
        assertThat(copy1, contains(filter1, filter2));

        // Modify the returned list and ensure it does not affect the appender's internal list
        copy1.clear();

        // Retrieve a second copy and verify the internal list is unchanged
        List<Filter<Object>> copy2 = appender.getCopyOfAttachedFiltersList();
        assertThat(copy2, contains(filter1, filter2));

        // Ensure the two copies are distinct objects
        assertNotSame(copy1, copy2);
    }
}
