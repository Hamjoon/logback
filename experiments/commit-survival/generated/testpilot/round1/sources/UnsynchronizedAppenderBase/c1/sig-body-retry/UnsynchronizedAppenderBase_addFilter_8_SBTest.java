package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link UnsynchronizedAppenderBase#addFilter(Filter)}.
 */
public class UnsynchronizedAppenderBase_addFilter_8_SBTest {

    /**
     * A minimal concrete appender needed to instantiate {@link UnsynchronizedAppenderBase}.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op – we only need the appender for filter handling.
        }
    }

    @Test
    public void testAddFilter() {
        // Arrange
        TestAppender appender = new TestAppender();
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = Mockito.mock(Filter.class);
        Mockito.when(mockFilter.decide(Mockito.any())).thenReturn(FilterReply.NEUTRAL);

        // Act – add a valid filter
        appender.addFilter(mockFilter);

        // Assert – the filter should be present in the attached filter list
        assertThat("Attached filter list should contain exactly one filter after addFilter",
                appender.getCopyOfAttachedFiltersList(), hasSize(1));
        assertThat("The attached filter should be the one we added",
                appender.getCopyOfAttachedFiltersList(), contains(mockFilter));

        // Act – add a null filter (should be ignored, not throw)
        appender.addFilter(null);

        // Assert – the filter list size must remain unchanged
        assertThat("Adding a null filter must not change the attached filter list size",
                appender.getCopyOfAttachedFiltersList(), hasSize(1));
        assertThat("The existing filter must still be the original one",
                appender.getCopyOfAttachedFiltersList(), contains(mockFilter));
    }
}
