package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link AppenderBase#getCopyOfAttachedFiltersList()}.
 */
public class AppenderBase_getCopyOfAttachedFiltersList_10_SBTest {

    /**
     * A minimal concrete AppenderBase implementation for testing.
     */
    private static class StringAppender extends AppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No-op for this test
        }
    }

    /**
     * A simple Filter implementation that always returns {@link FilterReply#NEUTRAL}.
     */
    private static class DummyFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            return FilterReply.NEUTRAL;
        }
    }

    @Test
    public void testGetCopyOfAttachedFiltersList() {
        // Arrange: create appender and attach a filter
        StringAppender appender = new StringAppender();
        DummyFilter filter = new DummyFilter();
        appender.addFilter(filter);

        // Act: obtain a copy of the attached filters list
        List<Filter<String>> firstCopy = appender.getCopyOfAttachedFiltersList();

        // Assert: the copy contains the filter we added
        assertNotNull("Returned list should not be null", firstCopy);
        assertEquals("List size should be 1 after adding a filter", 1, firstCopy.size());
        assertSame("The filter instance should be the one we added", filter, firstCopy.get(0));

        // Act: modify the returned list
        firstCopy.clear();

        // Assert: internal list inside the appender must remain unchanged
        List<Filter<String>> secondCopy = appender.getCopyOfAttachedFiltersList();
        assertEquals("Internal list should still contain the filter after external modification",
                1, secondCopy.size());
        assertSame("The filter should still be present in the internal list",
                filter, secondCopy.get(0));

        // Assert: each call returns a new list instance (i.e., not the same reference)
        assertNotSame("Each call should return a new list instance", firstCopy, secondCopy);
    }
}
