package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import org.mockito.Mockito;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class UnsynchronizedAppenderBase_getCopyOfAttachedFiltersList_10_STest {

    @Test
    public void testGetCopyOfAttachedFiltersList() {
        // Create a concrete instance of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<String> appender = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op for testing
            }
        };

        // Mock two filters
        @SuppressWarnings("unchecked")
        Filter<String> filter1 = (Filter<String>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> filter2 = (Filter<String>) Mockito.mock(Filter.class);

        // Attach the filters to the appender
        appender.addFilter(filter1);
        appender.addFilter(filter2);

        // Retrieve a copy of the attached filters list
        List<Filter<String>> copy1 = appender.getCopyOfAttachedFiltersList();

        // The copy should contain exactly the two filters we added (order not important)
        assertThat(copy1, containsInAnyOrder(filter1, filter2));

        // The returned list must be a new instance (i.e., not the internal list)
        List<Filter<String>> copy2 = appender.getCopyOfAttachedFiltersList();
        assertNotSame("Returned list should be a copy, not the internal list", copy1, copy2);

        // Mutating the copy must not affect the appender's internal state
        copy1.clear();
        List<Filter<String>> copyAfterClear = appender.getCopyOfAttachedFiltersList();
        assertEquals("Internal list should still contain two filters after external clear()", 2, copyAfterClear.size());
        assertThat(copyAfterClear, containsInAnyOrder(filter1, filter2));
    }
}
