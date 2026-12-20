package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class AppenderBase_doAppend_2_STest {

    // concrete AppenderBase that records whether append() was invoked
    private static class TestAppender extends AppenderBase<String> {
        boolean appended = false;

        @Override
        protected void append(String eventObject) {
            appended = true;
        }
    }

    @Test
    public void testDoAppend() {
        // ----- common test fixtures -----
        // mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // create the appender and inject the mocked context
        TestAppender appender = new TestAppender();
        appender.setContext(mockContext);

        // -------------------------------------------------
        // 1. not‑started appender should emit a WarnStatus
        // -------------------------------------------------
        appender.doAppend("event-not-started");
        // verify a WarnStatus was added
        Mockito.verify(mockStatusManager).add(Mockito.<Status>argThat(s -> s instanceof WarnStatus));
        // append() must not have been called
        assertFalse("append() must not be called when appender is not started", appender.appended);

        // reset interactions for the next scenario
        Mockito.reset(mockStatusManager);
        appender.appended = false;

        // -------------------------------------------------
        // 2. started appender with a DENY filter – append() not called
        // -------------------------------------------------
        appender.start(); // now the appender is started

        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(denyFilter.decide("event-denied")).thenReturn(FilterReply.DENY);
        appender.addFilter(denyFilter);

        appender.doAppend("event-denied");
        // append() must not have been called
        assertFalse("append() must not be called when filter denies the event", appender.appended);
        // no status should be added for a denied event
        Mockito.verify(mockStatusManager, Mockito.never()).add(Mockito.any(Status.class));

        // -------------------------------------------------
        // 3. started appender with an ACCEPT filter – append() called
        // -------------------------------------------------
        appender.clearAllFilters(); // remove previous filter

        @SuppressWarnings("unchecked")
        Filter<String> acceptFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(acceptFilter.decide("event-accepted")).thenReturn(FilterReply.ACCEPT);
        appender.addFilter(acceptFilter);

        appender.appended = false; // reset flag
        appender.doAppend("event-accepted");
        // append() must have been called
        assertTrue("append() must be called when filter accepts the event", appender.appended);
        // still no status should be added
        Mockito.verify(mockStatusManager, Mockito.never()).add(Mockito.any(Status.class));
    }
}
