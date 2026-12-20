package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link AppenderBase#doAppend(Object)} method.
 * The test covers three important branches:
 * <ul>
 *   <li>Appending when the appender has not been started – a {@link WarnStatus} must be added and no
 *       event is appended.</li>
 *   <li>Appending when a filter returns {@link FilterReply#DENY} – the event must be dropped.</li>
 *   <li>Appending when a filter returns {@link FilterReply#ACCEPT} or when no filter is present –
 *       the event must be passed to {@link AppenderBase#append(Object)}.</li>
 * </ul>
 */
public class AppenderBase_doAppend_2_STest {

    /**
     * Simple concrete implementation of {@link AppenderBase} that counts how many times
     * {@link #append(Object)} is invoked.
     */
    private static class CountingAppender extends AppenderBase<String> {
        private int appendCount = 0;

        @Override
        protected void append(String eventObject) {
            appendCount++;
        }

        int getAppendCount() {
            return appendCount;
        }
    }

    @Test
    public void testDoAppend() {
        // --------------------------------------------------------------------
        // 1. Appender not started – should log a WarnStatus and not call append()
        // --------------------------------------------------------------------
        CountingAppender appender = new CountingAppender();
        appender.setContext(new ContextBase()); // needed for status handling
        appender.doAppend("event-1");
        assertEquals("append() must not be called when appender is not started", 0, appender.getAppendCount());
        assertNotNull("StatusManager must be present", appender.getStatusManager());
        boolean hasWarn = appender.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains("non started"));
        assertTrue("A WarnStatus about a non‑started appender must be recorded", hasWarn);

        // --------------------------------------------------------------------
        // 2. Start the appender – normal operation can now be exercised
        // --------------------------------------------------------------------
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        // --------------------------------------------------------------------
        // 3. Filter that returns DENY – append() must NOT be invoked
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(denyFilter.decide(Mockito.any())).thenReturn(FilterReply.DENY);
        appender.addFilter(denyFilter);

        appender.doAppend("event-2");
        assertEquals("append() must not be called when filter denies", 0, appender.getAppendCount());
        Mockito.verify(denyFilter).decide(Mockito.any());

        // --------------------------------------------------------------------
        // 4. Filter that returns ACCEPT – append() must be invoked exactly once
        // --------------------------------------------------------------------
        appender.clearAllFilters();
        @SuppressWarnings("unchecked")
        Filter<String> acceptFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(acceptFilter.decide(Mockito.any())).thenReturn(FilterReply.ACCEPT);
        appender.addFilter(acceptFilter);

        appender.doAppend("event-3");
        assertEquals("append() must be called once for ACCEPT reply", 1, appender.getAppendCount());
        Mockito.verify(acceptFilter).decide(Mockito.any());

        // --------------------------------------------------------------------
        // 5. No filter (or a NEUTRAL reply) – append() must be invoked again
        // --------------------------------------------------------------------
        appender.clearAllFilters(); // now the chain is empty → NEUTRAL
        appender.doAppend("event-4");
        assertEquals("append() must be called again when no filter blocks the event", 2, appender.getAppendCount());
    }
}
