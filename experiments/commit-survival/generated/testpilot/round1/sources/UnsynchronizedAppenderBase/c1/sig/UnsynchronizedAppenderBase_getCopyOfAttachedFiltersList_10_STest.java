package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterAttachableImpl;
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

        // Verify that an empty list is returned when no filters are attached
        List<Filter<Object>> emptyCopy = appender.getCopyOfAttachedFiltersList();
        assertNotNull(emptyCopy);
        assertTrue(emptyCopy.isEmpty());

        // Create two simple filter mocks
        @SuppressWarnings("unchecked")
        Filter<Object> filter1 = (Filter<Object>) org.mockito.Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filter2 = (Filter<Object>) org.mockito.Mockito.mock(Filter.class);

        // Attach the filters
        appender.addFilter(filter1);
        appender.addFilter(filter2);

        // Retrieve a copy of the attached filters list
        List<Filter<Object>> copy1 = appender.getCopyOfAttachedFiltersList();

        // The copy should contain both filters in the order they were added
        assertThat(copy1, contains(filter1, filter2));
        assertEquals(2, copy1.size());

        // Mutate the returned copy and ensure the appender's internal list is unaffected
        copy1.remove(0);
        assertEquals(1, copy1.size()); // the copy reflects the removal
        List<Filter<Object>> copy2 = appender.getCopyOfAttachedFiltersList();
        assertThat(copy2, contains(filter1, filter2)); // internal list unchanged
        assertEquals(2, copy2.size());

        // Adding another filter after the first copy should be reflected in a new copy
        @SuppressWarnings("unchecked")
        Filter<Object> filter3 = (Filter<Object>) org.mockito.Mockito.mock(Filter.class);
        appender.addFilter(filter3);
        List<Filter<Object>> copy3 = appender.getCopyOfAttachedFiltersList();
        assertThat(copy3, contains(filter1, filter2, filter3));
        assertEquals(3, copy3.size());
    }
}
