package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.List;

/**
 * Tests for {@link UnsynchronizedAppenderBase#getCopyOfAttachedFiltersList()}.
 */
public class UnsynchronizedAppenderBase_getCopyOfAttachedFiltersList_10_STest {

    // Minimal concrete subclass so we can instantiate the abstract UnsynchronizedAppenderBase
    private static class TestAppender extends UnsynchronizedAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }
    }

    @Test
    public void testGetCopyOfAttachedFiltersList() {
        // Arrange: create appender and attach two mock filters
        TestAppender appender = new TestAppender();
        @SuppressWarnings("unchecked")
        Filter<Object> filter1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filter2 = (Filter<Object>) Mockito.mock(Filter.class);
        appender.addFilter(filter1);
        appender.addFilter(filter2);

        // Act: obtain a copy of the attached filters list
        List<Filter<Object>> copy = appender.getCopyOfAttachedFiltersList();

        // Assert: the copy reflects the attached filters
        assertEquals("Copy should contain exactly two filters", 2, copy.size());
        assertTrue("Copy should contain filter1", copy.contains(filter1));
        assertTrue("Copy should contain filter2", copy.contains(filter2));

        // Modify the returned copy and verify it does NOT affect the appender's internal list
        @SuppressWarnings("unchecked")
        Filter<Object> extraFilter = (Filter<Object>) Mockito.mock(Filter.class);
        copy.add(extraFilter);               // change the copy only
        List<Filter<Object>> copyAfterModification = appender.getCopyOfAttachedFiltersList();

        // The appender's list should still have only the original two filters
        assertEquals("Appender's internal list must remain unchanged after modifying the copy",
                2, copyAfterModification.size());
        assertTrue("Appender's list must still contain filter1",
                copyAfterModification.contains(filter1));
        assertTrue("Appender's list must still contain filter2",
                copyAfterModification.contains(filter2));

        // The previously obtained copy should reflect the manual addition (showing it is a separate list)
        assertEquals("The previously obtained copy should now have three elements",
                3, copy.size());
        assertTrue("The previously obtained copy should contain the extra filter",
                copy.contains(extraFilter));
    }
}
