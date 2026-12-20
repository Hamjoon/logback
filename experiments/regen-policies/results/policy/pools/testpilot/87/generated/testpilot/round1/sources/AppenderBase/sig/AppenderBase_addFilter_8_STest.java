package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderBase#addFilter(Filter)}.
 */
public class AppenderBase_addFilter_8_STest {

    // Minimal concrete AppenderBase implementation for testing.
    private static class TestAppender extends AppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // no‑op
        }
    }

    @Test
    public void testAddFilter() {
        // Arrange
        TestAppender appender = new TestAppender();
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = Mockito.mock(Filter.class);

        // Act – add a valid filter
        appender.addFilter(mockFilter);

        // Assert – the filter is stored in the internal filter chain
        assertEquals("Exactly one filter should be attached", 1,
                appender.getCopyOfAttachedFiltersList().size());
        assertSame("The attached filter should be the one we added",
                mockFilter, appender.getCopyOfAttachedFiltersList().get(0));

        // Act & Assert – adding a null filter must throw IllegalArgumentException
        try {
            appender.addFilter(null);
            fail("addFilter(null) should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // expected exception
            assertEquals("filter cannot be null", e.getMessage());
        }
    }
}
