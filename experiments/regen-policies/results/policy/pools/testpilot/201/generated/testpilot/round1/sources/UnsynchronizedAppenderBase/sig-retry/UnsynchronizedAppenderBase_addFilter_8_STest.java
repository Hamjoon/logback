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

    /**
     * Verify that a filter added via {@code addFilter} is stored in the appender's
     * filter chain and can be retrieved through the public {@code getCopyOfAttachedFiltersList}
     * method.
     */
    @Test
    public void testAddFilter() {
        // Arrange: a concrete appender (the class is abstract) and a mock filter.
        TestAppender appender = new TestAppender();
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = (Filter<String>) Mockito.mock(Filter.class);
        // The filter must return a deterministic reply; this is not required for the
        // addFilter test but makes the mock more realistic.
        Mockito.when(mockFilter.decide(Mockito.any())).thenReturn(FilterReply.NEUTRAL);

        // Act: add the filter to the appender.
        appender.addFilter(mockFilter);

        // Assert: the filter chain contains exactly the added filter.
        java.util.List<Filter<String>> chain = appender.getCopyOfAttachedFiltersList();
        assertEquals("Filter chain should contain exactly one filter", 1, chain.size());
        assertThat("Filter chain should contain the mock filter", chain, Matchers.hasItem(mockFilter));
    }

    /**
     * Minimal concrete implementation of {@link UnsynchronizedAppenderBase}
     * required for testing the non‑abstract behaviour.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op: we are only interested in filter handling.
        }
    }
}
