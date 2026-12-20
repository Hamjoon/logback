package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_getCopyOfAttachedFiltersList_10_SBTest {

    @Test
    public void testGetCopyOfAttachedFiltersList() {
        // Create a minimal concrete UnsynchronizedAppenderBase instance
        UnsynchronizedAppenderBase<String> appender = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for testing
            }
        };

        // Initially the list should be empty
        List<Filter<String>> initialCopy = appender.getCopyOfAttachedFiltersList();
        assertNotNull("Copy should never be null", initialCopy);
        assertTrue("Initially there should be no filters attached", initialCopy.isEmpty());

        // Attach a mock filter
        @SuppressWarnings("unchecked")
        Filter<String> filter1 = (Filter<String>) Mockito.mock(Filter.class);
        appender.addFilter(filter1);

        // Retrieve a fresh copy and verify its contents
        List<Filter<String>> copyAfterFirstAdd = appender.getCopyOfAttachedFiltersList();
        assertEquals("Exactly one filter should be attached", 1, copyAfterFirstAdd.size());
        assertSame("The attached filter should be the mock we added", filter1, copyAfterFirstAdd.get(0));

        // Modify the returned list and ensure the appender's internal list is unaffected
        copyAfterFirstAdd.clear();
        assertTrue("Clearing the copy must not affect the appender's internal list",
                appender.getCopyOfAttachedFiltersList().size() == 1);

        // Add a second filter and verify that a previously obtained copy does not change
        @SuppressWarnings("unchecked")
        Filter<String> filter2 = (Filter<String>) Mockito.mock(Filter.class);
        appender.addFilter(filter2);

        List<Filter<String>> copyAfterSecondAdd = appender.getCopyOfAttachedFiltersList();
        assertEquals("Now two filters should be attached", 2, copyAfterSecondAdd.size());
        assertTrue("The first copy should still contain only the first filter",
                copyAfterFirstAdd.isEmpty()); // we cleared it earlier, it stays empty

        // Ensure each call returns a new list instance (i.e., not the same reference)
        assertNotSame("Each call must return a new list instance",
                copyAfterFirstAdd, copyAfterSecondAdd);
    }
}
