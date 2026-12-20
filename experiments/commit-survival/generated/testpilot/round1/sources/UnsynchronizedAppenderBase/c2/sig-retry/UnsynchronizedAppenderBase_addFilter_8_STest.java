package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.List;

/**
 * Tests for {@link UnsynchronizedAppenderBase#addFilter(Filter)}.
 */
public class UnsynchronizedAppenderBase_addFilter_8_STest {

    @Test
    public void testAddFilter() {
        // -----------------------------------------------------------------
        // Create a concrete instance of the abstract UnsynchronizedAppenderBase
        // -----------------------------------------------------------------
        UnsynchronizedAppenderBase<String> appender = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for the test
            }
        };

        // Attach a BasicStatusManager so we can inspect warning messages
        BasicStatusManager statusManager = new BasicStatusManager();
        ContextBase context = new ContextBase();
        context.setStatusManager(statusManager);
        appender.setContext(context);

        // -----------------------------------------------------------------
        // 1. Verify that adding a real filter stores it in the internal list
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = (Filter<String>) Mockito.mock(Filter.class);
        // default behavior of the mock – return NEUTRAL for any event
        Mockito.when(mockFilter.decide(Mockito.anyString())).thenReturn(FilterReply.NEUTRAL);

        // pre‑condition: no filters attached
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());

        // add the filter
        appender.addFilter(mockFilter);

        // post‑condition: the filter list contains exactly the mock we added
        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertThat(attached, Matchers.contains(mockFilter));

        // -----------------------------------------------------------------
        // 2. Adding a null filter must not change the list and must log a warning
        // -----------------------------------------------------------------
        appender.addFilter(null);

        // the list must still contain only the original filter
        List<Filter<String>> afterNull = appender.getCopyOfAttachedFiltersList();
        assertThat(afterNull, Matchers.contains(mockFilter));

        // a WarnStatus with the expected message must have been recorded
        List<ch.qos.logback.core.status.Status> statuses = statusManager.getCopyOfStatusList();
        assertThat(statuses, Matchers.hasItem(Matchers.instanceOf(WarnStatus.class)));
        boolean foundMessage = statuses.stream()
                .filter(s -> s instanceof WarnStatus)
                .anyMatch(s -> s.getMessage().contains("null filter"));
        assertTrue("Expected a WarnStatus about a null filter", foundMessage);
    }
}
