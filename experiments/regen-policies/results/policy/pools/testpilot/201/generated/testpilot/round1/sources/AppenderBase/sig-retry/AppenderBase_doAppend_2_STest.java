package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderBase_doAppend_2_STest {

    // Simple concrete appender that records whether append() was invoked.
    private static class RecordingAppender extends AppenderBase<String> {
        boolean appended = false;
        String lastEvent = null;

        @Override
        protected void append(String eventObject) {
            appended = true;
            lastEvent = eventObject;
        }
    }

    // Appender that deliberately throws an exception from append().
    private static class ExceptionThrowingAppender extends AppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            throw new RuntimeException("boom");
        }
    }

    @Test
    public void testDoAppend() {
        // -----------------------------------------------------------------
        // 1. doAppend on a non‑started appender should not invoke append()
        //    and must add a WarnStatus.
        // -----------------------------------------------------------------
        ContextBase ctx = new ContextBase();
        RecordingAppender appender = new RecordingAppender();
        appender.setContext(ctx);
        appender.doAppend("first");
        assertFalse("append() must not be called when appender is not started", appender.appended);
        // a WarnStatus should have been recorded
        StatusManager sm = ctx.getStatusManager();
        assertThat(sm.getCopyOfStatusList(), hasItem(
                allOf(
                        instanceOf(WarnStatus.class),
                        hasProperty("message", containsString("Attempted to append to non started appender"))
                )
        ));

        // -----------------------------------------------------------------
        // 2. When started, a DENY filter must prevent append().
        // -----------------------------------------------------------------
        appender.start();                     // now the appender is started
        appender.appended = false;            // reset flag
        // add a filter that always denies
        Filter<String> denyFilter = new Filter<String>() {
            @Override
            public FilterReply decide(String event) {
                return FilterReply.DENY;
            }
        };
        appender.addFilter(denyFilter);
        appender.doAppend("second");
        assertFalse("append() must not be called when a filter returns DENY", appender.appended);

        // -----------------------------------------------------------------
        // 3. With no denying filter (neutral), append() must be invoked.
        // -----------------------------------------------------------------
        // remove the deny filter by clearing the filter list (no public clear,
        // so we create a fresh appender instance)
        RecordingAppender appender2 = new RecordingAppender();
        appender2.setContext(ctx);
        appender2.start();
        appender2.doAppend("third");
        assertTrue("append() must be called when appender is started and filters are neutral", appender2.appended);
        assertEquals("third", appender2.lastEvent);

        // -----------------------------------------------------------------
        // 4. If append() throws, the exception is caught and an ErrorStatus is added.
        // -----------------------------------------------------------------
        ExceptionThrowingAppender badAppender = new ExceptionThrowingAppender();
        badAppender.setContext(ctx);
        badAppender.start();
        // clear previous statuses to focus on the new one
        sm.clear();
        badAppender.doAppend("boom");
        // verify an ErrorStatus containing the exception message was recorded
        assertThat(sm.getCopyOfStatusList(), hasItem(
                allOf(
                        instanceOf(ErrorStatus.class),
                        hasProperty("message", containsString("failed to append"))
                )
        ));
    }
}
