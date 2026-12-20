package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link UnsynchronizedAppenderBase#getCopyOfAttachedFiltersList()}.
 */
public class UnsynchronizedAppenderBase_getCopyOfAttachedFiltersList_10_SBTest {

    @Test
    public void testGetCopyOfAttachedFiltersList() {
        // Create a concrete instance of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<String> appender = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for testing
            }
        };

        // Verify that an empty list is returned when no filters are attached
        List<Filter<String>> emptyCopy = appender.getCopyOfAttachedFiltersList();
        assertNotNull(emptyCopy);
        assertTrue(emptyCopy.isEmpty());

        // Attach a mock filter
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = (Filter<String>) Mockito.mock(Filter.class);
        appender.addFilter(mockFilter);

        // First copy should contain the attached filter
        List<Filter<String>> firstCopy = appender.getCopyOfAttachedFiltersList();
        assertThat(firstCopy, contains(mockFilter));
        assertEquals(1, firstCopy.size());

        // A second call must return a *different* list instance (defensive copy)
        List<Filter<String>> secondCopy = appender.getCopyOfAttachedFiltersList();
        assertNotSame(firstCopy, secondCopy);
        assertThat(secondCopy, contains(mockFilter));

        // Mutating the first copy must not affect the appender's internal list
        firstCopy.clear();
        assertTrue(firstCopy.isEmpty());

        // The appender should still report the filter in a fresh copy
        List<Filter<String>> afterMutationCopy = appender.getCopyOfAttachedFiltersList();
        assertThat(afterMutationCopy, contains(mockFilter));
        assertEquals(1, afterMutationCopy.size());
    }
}
