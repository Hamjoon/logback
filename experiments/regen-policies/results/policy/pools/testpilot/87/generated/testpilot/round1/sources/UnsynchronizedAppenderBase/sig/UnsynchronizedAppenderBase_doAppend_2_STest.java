package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_doAppend_2_STest {

    // Simple concrete appender that records appended events
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {
        final List<String> events = new ArrayList<>();

        @Override
        protected void subAppend(String eventObject) {
            events.add(eventObject);
        }
    }

    @Test
    public void testDoAppend() {
        // -------------------------------------------------
        // 1. Appender not started – should add a WarnStatus
        // -------------------------------------------------
        TestAppender notStarted = new TestAppender();
        notStarted.doAppend("msg-not-started");
        assertThat(notStarted.getStatusManager().getCopyOfStatusList(),
                hasItem(instanceOf(WarnStatus.class)));

        // -------------------------------------------------
        // 2. Started appender with a DENY filter – subAppend must NOT be called
        // -------------------------------------------------
        TestAppender denyAppender = new TestAppender();
        denyAppender.start();

        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = Mockito.mock(Filter.class);
        Mockito.when(denyFilter.decide(Mockito.anyString())).thenReturn(FilterReply.DENY);
        denyAppender.addFilter(denyFilter);

        denyAppender.doAppend("msg-denied");
        assertTrue("No events should be recorded when filter denies", denyAppender.events.isEmpty());

        // -------------------------------------------------
        // 3. Started appender with a NEUTRAL filter – subAppend must be called
        // -------------------------------------------------
        TestAppender okAppender = new TestAppender();
        okAppender.start();

        @SuppressWarnings("unchecked")
        Filter<String> neutralFilter = Mockito.mock(Filter.class);
        Mockito.when(neutralFilter.decide(Mockito.anyString())).thenReturn(FilterReply.NEUTRAL);
        okAppender.addFilter(neutralFilter);

        okAppender.doAppend("msg-accepted");
        assertEquals("Exactly one event should be recorded", 1, okAppender.events.size());
        assertEquals("The recorded event must match the appended message", "msg-accepted", okAppender.events.get(0));
    }
}
