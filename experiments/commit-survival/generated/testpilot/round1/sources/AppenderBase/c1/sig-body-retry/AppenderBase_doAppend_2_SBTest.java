package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link AppenderBase#doAppend(Object)} covering guard handling,
 * non‑started state, filter denial, normal appending and exception handling.
 */
public class AppenderBase_doAppend_2_SBTest {

    // Simple concrete appender used for the tests
    private static class TestAppender extends AppenderBase<String> {
        final List<String> events = new ArrayList<>();
        boolean throwException = false;

        @Override
        protected void append(String eventObject) {
            if (throwException) {
                throw new RuntimeException("forced failure");
            }
            events.add(eventObject);
        }
    }

    @Test
    public void testDoAppend() throws Exception {
        // -------------------------------------------------
        // 1. Guard re‑entry: if guard is true the method must return immediately.
        // -------------------------------------------------
        TestAppender guardAppender = new TestAppender();
        // give the appender a context so that its StatusManager is non‑null
        guardAppender.setContext(new ContextBase());
        // set the private 'guard' field to true via reflection
        Field guardField = AppenderBase.class.getDeclaredField("guard");
        guardField.setAccessible(true);
        guardField.setBoolean(guardAppender, true);
        guardAppender.doAppend("msg1");
        assertTrue("No event should be appended when guard is true", guardAppender.events.isEmpty());

        // -------------------------------------------------
        // 2. Not started: should emit a WarnStatus and not append.
        // -------------------------------------------------
        TestAppender notStartedAppender = new TestAppender();
        notStartedAppender.setContext(new ContextBase());
        notStartedAppender.doAppend("msg2");
        List<Status> warnStatuses = notStartedAppender.getStatusManager().getCopyOfStatusList();
        assertThat("A WarnStatus must be added when appender is not started",
                warnStatuses, Matchers.hasItem(Matchers.instanceOf(WarnStatus.class)));
        assertTrue("No event should be appended when not started", notStartedAppender.events.isEmpty());

        // -------------------------------------------------
        // 3. Filter denies the event: append must not be called.
        // -------------------------------------------------
        TestAppender filterDenyAppender = new TestAppender();
        filterDenyAppender.setContext(new ContextBase());
        filterDenyAppender.start();
        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(denyFilter.decide(Mockito.any())).thenReturn(FilterReply.DENY);
        filterDenyAppender.addFilter(denyFilter);
        filterDenyAppender.doAppend("msg3");
        assertTrue("Event must be denied by filter", filterDenyAppender.events.isEmpty());

        // -------------------------------------------------
        // 4. Normal flow: started, no filter, successful append.
        // -------------------------------------------------
        TestAppender normalAppender = new TestAppender();
        normalAppender.setContext(new ContextBase());
        normalAppender.start();
        normalAppender.doAppend("msg4");
        assertEquals("Exactly one event should be appended", 1, normalAppender.events.size());
        assertEquals("Appended event must match the input", "msg4", normalAppender.events.get(0));

        // -------------------------------------------------
        // 5. Append throws an exception: an ErrorStatus must be recorded.
        // -------------------------------------------------
        TestAppender exceptionAppender = new TestAppender();
        exceptionAppender.setContext(new ContextBase());
        exceptionAppender.start();
        exceptionAppender.throwException = true;
        exceptionAppender.doAppend("msg5");
        List<Status> errorStatuses = exceptionAppender.getStatusManager().getCopyOfStatusList();
        boolean hasError = errorStatuses.stream()
                .anyMatch(s -> s instanceof ErrorStatus);
        assertTrue("An ErrorStatus must be added when append throws", hasError);
        // even though append failed, the event list must stay empty
        assertTrue("No event should be recorded after a failing append", exceptionAppender.events.isEmpty());
    }
}
