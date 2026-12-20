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

        // Initially the list should be empty
        List<Filter<String>> initialCopy = appender.getCopyOfAttachedFiltersList();
        assertNotNull("Returned list must not be null", initialCopy);
        assertTrue("Initially there should be no attached filters", initialCopy.isEmpty());

        // Create a mock filter and attach it
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = (Filter<String>) Mockito.mock(Filter.class);
        appender.addFilter(mockFilter);

        // The copy should now contain exactly the attached filter
        List<Filter<String>> afterAddCopy = appender.getCopyOfAttachedFiltersList();
        assertEquals("There should be exactly one filter attached", 1, afterAddCopy.size());
        assertSame("The attached filter should be the same instance", mockFilter, afterAddCopy.get(0));

        // Modifying the returned list must not affect the internal list
        afterAddCopy.clear();
        List<Filter<String>> afterClearCopy = appender.getCopyOfAttachedFiltersList();
        assertEquals("Internal list must remain unchanged after external clear()", 1, afterClearCopy.size());
        assertSame("Filter must still be present after external clear()", mockFilter, afterClearCopy.get(0));
    }
}
