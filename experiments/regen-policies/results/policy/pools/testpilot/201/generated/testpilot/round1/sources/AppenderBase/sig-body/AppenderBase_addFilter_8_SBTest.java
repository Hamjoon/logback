package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class AppenderBase_addFilter_8_SBTest {

    @Test
    public void testAddFilter() {
        // Arrange: create a concrete AppenderBase instance and a mock filter
        TestAppender appender = new TestAppender();
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = (Filter<String>) Mockito.mock(Filter.class);

        // Act: add the filter
        appender.addFilter(mockFilter);

        // Assert: the filter list contains the added filter
        List<Filter<String>> filters = appender.getCopyOfFilterList();
        assertEquals("Filter list size should be 1 after adding a filter", 1, filters.size());
        assertSame("The filter in the list should be the one that was added", mockFilter, filters.get(0));

        // Also verify that adding a null filter throws IllegalArgumentException
        try {
            appender.addFilter(null);
            fail("addFilter(null) should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }

    /**
     * Minimal concrete implementation of {@link AppenderBase} for testing purposes.
     */
    private static class TestAppender extends AppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No-op for test
        }
    }
}
