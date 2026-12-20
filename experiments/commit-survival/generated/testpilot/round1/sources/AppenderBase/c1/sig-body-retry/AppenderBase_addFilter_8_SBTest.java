package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link AppenderBase#addFilter(Filter)}.
 */
public class AppenderBase_addFilter_8_SBTest {

    /**
     * Retrieves the internal filter list of the given {@link AppenderBase} instance via reflection.
     *
     * @param appender the appender whose filter list should be accessed
     * @return the mutable list that stores the filters
     */
    @SuppressWarnings("unchecked")
    private static List<Filter<String>> getFilters(AppenderBase<String> appender) {
        try {
            Field field = AppenderBase.class.getDeclaredField("filterList");
            field.setAccessible(true);
            return (List<Filter<String>>) field.get(appender);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access filter list via reflection", e);
        }
    }

    @Test
    public void testAddFilter() {
        // Create a minimal concrete AppenderBase instance.
        AppenderBase<String> appender = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for the test
            }
        };

        // Initially there must be no filters attached.
        assertTrue("Filter list should be empty before adding any filter",
                getFilters(appender).isEmpty());

        // Create a mock Filter.
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = Mockito.mock(Filter.class);

        // Add the mock filter to the appender.
        appender.addFilter(mockFilter);

        // Verify that the filter list now contains exactly the mock filter.
        assertThat("Filter list should contain the added filter",
                getFilters(appender),
                Matchers.contains(mockFilter));

        // Adding a filter must not start it automatically – start() should not have been called.
        Mockito.verify(mockFilter, Mockito.never()).start();

        // Adding the same filter again should result in two entries (the contract does not forbid duplicates).
        appender.addFilter(mockFilter);
        assertThat("Filter list should contain two entries after adding the same filter twice",
                getFilters(appender),
                Matchers.contains(mockFilter, mockFilter));
    }
}
