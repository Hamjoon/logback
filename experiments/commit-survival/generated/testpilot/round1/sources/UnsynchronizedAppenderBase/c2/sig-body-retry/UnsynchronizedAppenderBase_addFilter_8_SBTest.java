package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.List;

/**
 * Tests for {@link UnsynchronizedAppenderBase#addFilter(Filter)}.
 *
 * The current Logback implementation does **not** throw an {@code IllegalArgumentException}
 * when a {@code null} filter is added. Instead it simply ignores the call (and logs a
 * warning status). This test reflects that behaviour.
 */
public class UnsynchronizedAppenderBase_addFilter_8_SBTest {

    @Test
    public void testAddFilter() {
        // Create a concrete instance of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<String> appender = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for testing
            }
        };

        // Verify that the internal filter list is initially empty
        List<Filter<String>> initialFilters = appender.getCopyOfAttachedFiltersList();
        assertTrue("Filter list should be empty before adding any filter", initialFilters.isEmpty());

        // Create a mock filter and add it
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = (Filter<String>) Mockito.mock(Filter.class);
        appender.addFilter(mockFilter);

        // The filter should now be present in the attached filter list
        List<Filter<String>> afterAddFilters = appender.getCopyOfAttachedFiltersList();
        assertThat("Filter list should contain the added filter", afterAddFilters, Matchers.hasItem(mockFilter));

        // Adding a null filter should be ignored (no exception thrown) and the filter list
        // should remain unchanged.
        appender.addFilter(null);
        List<Filter<String>> afterNullAddFilters = appender.getCopyOfAttachedFiltersList();
        assertEquals("Filter list size should remain unchanged after adding null",
                afterAddFilters.size(), afterNullAddFilters.size());
        assertThat("Filter list should still contain the previously added filter",
                afterNullAddFilters, Matchers.hasItem(mockFilter));
    }
}
