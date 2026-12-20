package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.List;

/**
 * Tests for {@link UnsynchronizedAppenderBase#addFilter(Filter)}.
 */
public class UnsynchronizedAppenderBase_addFilter_8_STest {

    /**
     * Verifies that a non‑null filter is stored in the appender's filter chain
     * and that adding a {@code null} filter results in an {@link IllegalArgumentException}.
     */
    @Test
    public void testAddFilter() {
        // Arrange: a concrete appender (the abstract class needs a concrete subclass)
        TestAppender appender = new TestAppender();

        // A mock filter to be added
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(mockFilter.decide(Mockito.anyString())).thenReturn(FilterReply.NEUTRAL);

        // Act: add the filter
        appender.addFilter(mockFilter);

        // Assert: the filter chain now contains exactly the added filter
        List<Filter<String>> filters = appender.getFilters();
        assertThat("Filter list should contain exactly one element", filters, Matchers.hasSize(1));
        assertSame("The stored filter should be the same instance that was added", mockFilter, filters.get(0));

        // Act & Assert: adding a null filter must throw IllegalArgumentException
        try {
            appender.addFilter(null);
            fail("Expected IllegalArgumentException when adding a null filter");
        } catch (IllegalArgumentException e) {
            // expected exception – test passes
            assertThat(e.getMessage(), Matchers.containsString("filter cannot be null"));
        }
    }

    /**
     * Minimal concrete implementation of {@link UnsynchronizedAppenderBase}
     * required for testing the filter‑related behaviour.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op: this test does not need to actually append anything.
        }

        /**
         * Exposes a copy of the internal filter list for verification in tests.
         *
         * @return a new {@link java.util.ArrayList} containing the filters currently
         *         registered with this appender.
         */
        public List<Filter<String>> getFilters() {
            // {@code filterList} is a protected field in {@link AppenderBase},
            // which {@link UnsynchronizedAppenderBase} inherits.
            return new java.util.ArrayList<>(filterList);
        }
    }
}
