package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link UnsynchronizedAppenderBase#addFilter(Filter)}.
 */
public class UnsynchronizedAppenderBase_addFilter_8_SBTest {

    /**
     * Verifies that {@code addFilter} delegates to the internal {@link FilterAttachableImpl}
     * and that a {@code null} filter is rejected with an {@link IllegalArgumentException}.
     */
    @Test
    public void testAddFilter() {
        // Arrange: a concrete appender and a mock filter
        TestAppender appender = new TestAppender();
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = (Filter<String>) Mockito.mock(Filter.class);

        // Pre‑condition: no filters attached
        assertTrue("Filter list should be empty before adding", appender.getCopyOfAttachedFiltersList().isEmpty());

        // Act: add a valid filter
        appender.addFilter(mockFilter);

        // Assert: the filter is now attached
        assertThat("Filter list should contain the added filter",
                appender.getCopyOfAttachedFiltersList(),
                Matchers.contains(mockFilter));

        // Act & Assert: adding a null filter must throw IllegalArgumentException
        try {
            appender.addFilter(null);
            fail("addFilter(null) should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path – test passes
        }
    }

    /**
     * Minimal concrete implementation of {@link UnsynchronizedAppenderBase}
     * required for testing the filter‑related behaviour.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op: this test does not exercise actual appending.
        }
    }
}
