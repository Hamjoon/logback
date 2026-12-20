package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.List;

/**
 * Tests for {@link AppenderBase#addFilter(Filter)}.
 */
public class AppenderBase_addFilter_8_SBTest {

    /**
     * A minimal concrete implementation of {@link AppenderBase} so that we can
     * instantiate it and exercise the {@code addFilter} method.
     */
    private static class DummyAppender extends AppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op: we only need the filter‑handling behaviour.
        }
    }

    @Test
    public void testAddFilter() {
        // Arrange: create a dummy appender and a mock filter.
        DummyAppender appender = new DummyAppender();
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = (Filter<String>) Mockito.mock(Filter.class);

        // Act: add the filter to the appender.
        appender.addFilter(mockFilter);

        // Assert: the filter should be present in the appender's internal list.
        List<Filter<String>> attachedFilters = appender.getCopyOfAttachedFiltersList();
        assertEquals("Exactly one filter should be attached", 1, attachedFilters.size());
        assertSame("The attached filter should be the one we added", mockFilter, attachedFilters.get(0));
    }
}
