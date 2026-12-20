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

import java.util.List;

/**
 * Tests for {@link UnsynchronizedAppenderBase#addFilter(Filter)}.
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

        // Adding a null filter should result in an IllegalArgumentException
        try {
            appender.addFilter(null);
            fail("addFilter(null) should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
