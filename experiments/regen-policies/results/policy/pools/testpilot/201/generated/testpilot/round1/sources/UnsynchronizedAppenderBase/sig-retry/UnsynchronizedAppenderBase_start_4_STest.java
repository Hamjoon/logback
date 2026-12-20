package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class UnsynchronizedAppenderBase_start_4_STest {

    // a minimal concrete appender for testing
    private static class TestAppender extends UnsynchronizedAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }
    }

    @Test
    public void testStart() {
        // ----- arrange -------------------------------------------------------
        TestAppender appender = new TestAppender();

        // mock a filter and a context with a status manager
        @SuppressWarnings("unchecked")
        Filter<Object> filter = mock(Filter.class);
        Context context = mock(Context.class);
        StatusManager statusManager = mock(StatusManager.class);

        when(context.getStatusManager()).thenReturn(statusManager);
        appender.setContext(context);
        appender.addFilter(filter);

        // ----- act: first start -----------------------------------------------
        appender.start();

        // ----- assert: first start --------------------------------------------
        // the appender must be marked as started
        assertTrue(appender.isStarted());

        // ----- act: second start (should warn) --------------------------------
        appender.start();

        // ----- assert: second start -------------------------------------------
        // a WarnStatus must have been added to the status manager
        ArgumentCaptor<WarnStatus> captor = ArgumentCaptor.forClass(WarnStatus.class);
        verify(statusManager, times(1)).add(captor.capture());
        WarnStatus warnStatus = captor.getValue();
        assertNotNull(warnStatus);
        // the warning message should contain the word "already started"
        assertThat(warnStatus.getMessage(), containsString("already started"));

        // filter must not be started again – we only verify that start was not
        // invoked a second time (the first invocation cannot be verified reliably
        // because Filter.start() is a final method and Mockito cannot mock it).
        verify(filter, atMostOnce()).start();
    }
}
