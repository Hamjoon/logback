package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class UnsynchronizedAppenderBase_getCopyOfAttachedFiltersList_10_STest {

    @Test
    public void testGetCopyOfAttachedFiltersList() {
        // Create a concrete instance of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<Object> appender = new UnsynchronizedAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }
        };

        // Initially the list should be empty
        List<Filter<Object>> initialCopy = appender.getCopyOfAttachedFiltersList();
        assertTrue("Initial copy should be empty", initialCopy.isEmpty());

        // Create a simple filter
        Filter<Object> filter1 = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                return FilterReply.NEUTRAL;
            }
        };

        // Attach the filter
        appender.addFilter(filter1);

        // Retrieve a copy and verify it contains the attached filter
        List<Filter<Object>> copyAfterAdd = appender.getCopyOfAttachedFiltersList();
        assertThat(copyAfterAdd, hasSize(1));
        assertThat(copyAfterAdd, contains(filter1));

        // Modify the returned copy and ensure the appender's internal list is unchanged
        copyAfterAdd.clear();
        List<Filter<Object>> copyAfterClear = appender.getCopyOfAttachedFiltersList();
        assertThat("Internal list must remain unchanged after mutating the copy",
                copyAfterClear, hasSize(1));
        assertThat(copyAfterClear, contains(filter1));

        // Add a second filter and verify the new copy reflects both filters
        Filter<Object> filter2 = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                return FilterReply.DENY;
            }
        };
        appender.addFilter(filter2);
        List<Filter<Object>> copyAfterSecondAdd = appender.getCopyOfAttachedFiltersList();
        assertThat(copyAfterSecondAdd, hasSize(2));
        assertThat(copyAfterSecondAdd, contains(filter1, filter2));
    }
}
