package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.List;

/**
 * Tests for {@link AppenderBase#getCopyOfAttachedFiltersList()}.
 */
public class AppenderBase_getCopyOfAttachedFiltersList_10_STest {

    // Minimal concrete implementation of AppenderBase for testing purposes.
    private static class TestAppender extends AppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No-op – we only need the filter‑handling behaviour.
        }
    }

    @Test
    public void testGetCopyOfAttachedFiltersList() {
        // Arrange: create appender and attach two mock filters.
        TestAppender appender = new TestAppender();
        @SuppressWarnings("unchecked")
        Filter<Object> filter1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filter2 = (Filter<Object>) Mockito.mock(Filter.class);
        appender.addFilter(filter1);
        appender.addFilter(filter2);

        // Act: obtain a copy of the attached filters list.
        List<Filter<Object>> copy1 = appender.getCopyOfAttachedFiltersList();

        // Assert: the copy contains the two filters in insertion order.
        assertThat(copy1, Matchers.contains(filter1, filter2));
        assertEquals(2, copy1.size());

        // Modify the returned list and verify that the appender's internal list is unchanged.
        copy1.clear();
        List<Filter<Object>> copy2 = appender.getCopyOfAttachedFiltersList();
        assertEquals("Internal list should remain unchanged after mutating the returned copy",
                     2, copy2.size());
        assertThat(copy2, Matchers.contains(filter1, filter2));

        // Ensure that each call returns a new list instance (i.e., a true copy).
        assertNotSame("Each call must return a new list instance", copy1, copy2);
    }
}
