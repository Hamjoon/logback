package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class UnsynchronizedAppenderBase_doAppend_2_STest {

    // Simple concrete appender for testing that records appended events
    static class TestAppender extends UnsynchronizedAppenderBase<String> {
        final List<String> events = new ArrayList<>();

        @Override
        protected void append(String eventObject) {
            events.add(eventObject);
        }
    }

    @Test
    public void testDoAppend() {
        // ---------- 1. Not‑started appender should emit a WarnStatus ----------
        TestAppender appender = new TestAppender();

        // mock Context and StatusManager to capture the warning
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        appender.setContext(mockContext);

        // invoke doAppend while the appender is not started
        appender.doAppend("msg-not-started");

        // verify a WarnStatus was added
        ArgumentCaptor<WarnStatus> statusCaptor = ArgumentCaptor.forClass(WarnStatus.class);
        verify(mockStatusManager).add(statusCaptor.capture());
        WarnStatus capturedStatus = statusCaptor.getValue();
        assertThat(capturedStatus.getMessage(), containsString("non started appender"));

        // no event should have been appended
        assertTrue(appender.events.isEmpty());

        // reset mock to ignore the previous interaction
        reset(mockStatusManager);

        // ---------- 2. Started appender with a DENY filter ----------
        appender.start(); // now the appender is started

        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = mock(Filter.class);
        when(denyFilter.decide(any())).thenReturn(FilterReply.DENY);
        appender.addFilter(denyFilter);

        appender.doAppend("msg-denied");

        // filter should have been consulted
        verify(denyFilter).decide(any());

        // event must NOT be appended because the filter denied it
        assertTrue(appender.events.isEmpty());

        // ---------- 3. Started appender with an ACCEPT filter ----------
        appender.clearAllFilters(); // remove previous filter

        @SuppressWarnings("unchecked")
        Filter<String> acceptFilter = mock(Filter.class);
        when(acceptFilter.decide(any())).thenReturn(FilterReply.ACCEPT);
        appender.addFilter(acceptFilter);

        appender.doAppend("msg-accepted");

        // filter should have been consulted
        verify(acceptFilter).decide(any());

        // event must be appended now
        assertEquals(1, appender.events.size());
        assertEquals("msg-accepted", appender.events.get(0));
    }
}
