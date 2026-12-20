package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the {@link AppenderBase#doAppend(Object)} method.
 * The test covers the following behaviours:
 * <ul>
 *   <li>Appending when the appender is not started – a {@link WarnStatus} is added and no event is appended.</li>
 *   <li>Filtering – a {@link FilterReply#DENY} prevents the event from being appended.</li>
 *   <li>Successful append – the event reaches the concrete {@code append} implementation.</li>
 *   <li>Exception handling – a thrown exception from {@code append} results in an {@link ErrorStatus}.</li>
 * </ul>
 */
public class AppenderBase_doAppend_2_SBTest {

    /** Simple concrete appender that records appended events and can be forced to throw. */
    private static class TestAppender extends AppenderBase<String> {
        final List<String> appended = new ArrayList<>();
        boolean throwOnAppend = false;

        @Override
        protected void append(String eventObject) {
            if (throwOnAppend) {
                throw new RuntimeException("forced failure");
            }
            appended.add(eventObject);
        }
    }

    @Test
    public void testDoAppend() {
        // -----------------------------------------------------------------
        // 1. Appender not started – expect a WarnStatus and no append.
        // -----------------------------------------------------------------
        TestAppender appender = new TestAppender();
        // Provide a Context so that a StatusManager is available.
        Context context = new ContextBase();
        appender.setContext(context);
        appender.setName("test");
        // deliberately do NOT start the appender
        appender.doAppend("msg-not-started");

        // No event should have been recorded.
        assertTrue("No events should be appended when not started", appender.appended.isEmpty());

        // A WarnStatus should have been added.
        List<Status> statusList = appender.getStatusManager().getCopyOfStatusList();
        assertThat("A WarnStatus must be present", statusList, hasItem(instanceOf(WarnStatus.class)));
        WarnStatus warn = (WarnStatus) statusList.stream()
                .filter(s -> s instanceof WarnStatus)
                .findFirst()
                .orElse(null);
        assertNotNull("WarnStatus should not be null", warn);
        assertThat(warn.getMessage(), containsString("non started appender"));

        // -----------------------------------------------------------------
        // 2. Start the appender and add a DENY filter – event must be dropped.
        // -----------------------------------------------------------------
        appender.start();

        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(denyFilter.decide(Mockito.anyString())).thenReturn(FilterReply.DENY);
        appender.addFilter(denyFilter);

        appender.doAppend("msg-denied");
        assertTrue("Event should be denied by filter", appender.appended.isEmpty());

        // -----------------------------------------------------------------
        // 3. Change filter to ACCEPT – event must be appended.
        // -----------------------------------------------------------------
        Mockito.when(denyFilter.decide(Mockito.anyString())).thenReturn(FilterReply.ACCEPT);
        appender.doAppend("msg-accepted");
        assertEquals("Exactly one event should have been appended", 1, appender.appended.size());
        assertEquals("msg-accepted", appender.appended.get(0));

        // -----------------------------------------------------------------
        // 4. Force append() to throw – an ErrorStatus must be recorded.
        // -----------------------------------------------------------------
        appender.throwOnAppend = true;
        appender.doAppend("msg-failure");

        // The event should not be added to the list because append threw.
        assertEquals("Event list size must stay unchanged after exception", 1, appender.appended.size());

        // An ErrorStatus should have been added.
        List<Status> afterErrorStatus = appender.getStatusManager().getCopyOfStatusList();
        assertThat("An ErrorStatus must be present after exception",
                afterErrorStatus, hasItem(instanceOf(ErrorStatus.class)));
        ErrorStatus error = (ErrorStatus) afterErrorStatus.stream()
                .filter(s -> s instanceof ErrorStatus)
                .findFirst()
                .orElse(null);
        assertNotNull("ErrorStatus should not be null", error);
        assertThat(error.getMessage(), containsString("failed to append"));
        assertThat(error.getThrowable(), instanceOf(RuntimeException.class));
    }
}
