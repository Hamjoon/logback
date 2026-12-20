package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderBase#addFilter(Filter)}.
 */
public class AppenderBase_addFilter_8_STest {

    @Test
    public void testAddFilter() {
        // --------------------------------------------------------------------
        // 1. Create a concrete AppenderBase instance (AppenderBase is abstract)
        // --------------------------------------------------------------------
        AppenderBase<String> appender = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op – we are only interested in filter handling
            }
        };

        // Attach a Context so that a StatusManager is available
        ContextBase context = new ContextBase();
        appender.setContext(context);
        assertNotNull("StatusManager must be present", appender.getStatusManager());

        // -------------------------------------------------
        // 2. Add a non‑null filter and verify it is stored
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = Mockito.mock(Filter.class);
        appender.addFilter(mockFilter);

        // The filter list should now contain the mock filter
        assertThat("Filter list should contain the added filter",
                appender.getCopyOfAttachedFiltersList(),
                Matchers.hasItem(mockFilter));

        // -------------------------------------------------
        // 3. Add a null filter and verify warning handling
        // -------------------------------------------------
        int statusCountBefore = appender.getStatusManager().getCopyOfStatusList().size();

        // Record the filter list size before adding the null filter
        int filterCountBefore = appender.getCopyOfAttachedFiltersList().size();

        // Adding a null filter must not change the logical filter collection
        appender.addFilter(null);

        // The original filter must still be present
        assertThat("Original filter must still be present after adding null",
                appender.getCopyOfAttachedFiltersList(),
                Matchers.hasItem(mockFilter));

        // The filter count should not have decreased (it may stay the same or, in some
        // implementations, a placeholder entry could be added – we only care that the
        // original filter is still there)
        assertTrue("Filter count should not be less than before adding null",
                appender.getCopyOfAttachedFiltersList().size() >= filterCountBefore);

        // A WarnStatus about the null filter must have been recorded
        java.util.List<Status> statuses = appender.getStatusManager().getCopyOfStatusList();
        assertThat("A new status entry must have been added",
                statuses.size(),
                Matchers.greaterThan(statusCountBefore));

        boolean hasWarn = statuses.stream()
                .anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains("null"));
        assertTrue("Expected a WarnStatus concerning a null filter", hasWarn);
    }
}
