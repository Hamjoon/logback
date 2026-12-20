package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class AppenderBase_addFilter_8_STest {

    @Test
    public void testAddFilter() {
        // Create a minimal concrete AppenderBase instance
        AppenderBase<String> appender = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op
            }
        };

        // Initially there should be no attached filters
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());

        // Mock a filter and add it
        @SuppressWarnings("unchecked")
        Filter<String> filter1 = Mockito.mock(Filter.class);
        appender.addFilter(filter1);

        // Verify that the filter was added
        assertEquals(1, appender.getCopyOfAttachedFiltersList().size());
        assertSame(filter1, appender.getCopyOfAttachedFiltersList().get(0));

        // Add a second filter and verify ordering
        @SuppressWarnings("unchecked")
        Filter<String> filter2 = Mockito.mock(Filter.class);
        appender.addFilter(filter2);

        assertEquals(2, appender.getCopyOfAttachedFiltersList().size());
        assertThat(appender.getCopyOfAttachedFiltersList(), Matchers.contains(filter1, filter2));
    }
}
