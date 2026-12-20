package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderBase}.
 *
 * The suite covers:
 * <ul>
 *   <li>basic getter / setter behaviour</li>
 *   <li>Life‑cycle (start / stop / isStarted)</li>
 *   <li>normal {@code doAppend} execution</li>
 *   <li>filter handling (DENY, ACCEPT, NEUTRAL)</li>
 *   <li>guard against re‑entrancy</li>
 *   <li>exception handling inside {@code append}</li>
 *   <li>filter management API (add / clear / list)</li>
 *   <li>edge‑cases such as appending when not started and repeat‑limit handling</li>
 * </ul>
 *
 * A concrete test implementation {@code TestAppender} is provided
 * (it simply records appended events into a list).  The class also
 * overrides {@code addStatus} and {@code addError} from
 * {@link ContextAwareBase} so that warnings and errors can be inspected
 * without needing a real {@code Context} or {@code StatusManager}.
 */
public class AppenderBaseTest {

    /* -------------------------------------------------------------------- */
    /* Helper concrete implementation of AppenderBase for testing purposes. */
    /* -------------------------------------------------------------------- */
    private static class TestAppender extends AppenderBase<String> {

        final List<String> appended = new ArrayList<>();
        final List<Status> capturedStatuses = new ArrayList<>();
        final List<String> capturedErrors = new ArrayList<>();

        @Override
        protected void append(String eventObject) {
            // Normal path – just store the event.
            appended.add(eventObject);
        }

        // Capture WARN/INFO statuses.
        @Override
        public void addStatus(Status status) {
            capturedStatuses.add(status);
        }

        // Capture errors (both overloads).
        @Override
        public void addError(String msg) {
            capturedErrors.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            capturedErrors.add(msg + " : " + ex.getClass().getSimpleName());
        }
    }

    /* -------------------------------------------------------------------- */
    /* Simple filters used in the tests.                                    */
    /* -------------------------------------------------------------------- */
    private static class DenyFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            return FilterReply.DENY;
        }
    }

    private static class AcceptFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            return FilterReply.ACCEPT;
        }
    }

    private static class ExceptionFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            return FilterReply.NEUTRAL;
        }

        @Override
        public void start() {
            // No‑op – just to satisfy LifeCycle contract.
        }
    }

    /* -------------------------------------------------------------------- */
    /* Test cases                                                          */
    /* -------------------------------------------------------------------- */

    @Test
    public void testSetAndGetName_andToString() {
        TestAppender appender = new TestAppender();
        appender.setName("myAppender");
        assertEquals("myAppender", appender.getName());
        assertTrue(appender.toString().contains("myAppender"));
    }

    @Test
    public void testLifeCycleStartStopIsStarted() {
        TestAppender appender = new TestAppender();
        assertFalse(appender.isStarted());

        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testDoAppendWhenStartedNoFilter() {
        TestAppender appender = new TestAppender();
        appender.start();
        appender.doAppend("event1");
        assertEquals(1, appender.appended.size());
        assertEquals("event1", appender.appended.get(0));
    }

    @Test
    public void testDoAppendWhenNotStarted_RepeatsLimited() {
        TestAppender appender = new TestAppender();
        // appender is NOT started
        for (int i = 0; i < 7; i++) {
            appender.doAppend("msg-" + i);
        }
        // append should never be called
        assertTrue(appender.appended.isEmpty());

        // Only ALLOWED_REPEATS (5) WARN statuses should be recorded
        assertEquals(5, appender.capturedStatuses.size());
        for (Status s : appender.capturedStatuses) {
            assertTrue(s instanceof WarnStatus);
            assertTrue(s.getMessage().contains("Attempted to append to non started appender"));
        }
    }

    @Test
    public void testDoAppendWithDenyFilter() {
        TestAppender appender = new TestAppender();
        DenyFilter deny = new DenyFilter();
        deny.start(); // make it started (LifeCycle contract)
        appender.addFilter(deny);
        appender.start();

        appender.doAppend("shouldBeDenied");
        // Because the filter returns DENY, append must not be invoked.
        assertTrue(appender.appended.isEmpty());

        // No error or warning should be emitted – only filter decision.
        assertTrue(appender.capturedErrors.isEmpty());
        assertTrue(appender.capturedStatuses.isEmpty());
    }

    @Test
    public void testDoAppendWithAcceptFilter() {
        TestAppender appender = new TestAppender();
        AcceptFilter accept = new AcceptFilter();
        accept.start();
        appender.addFilter(accept);
        appender.start();

        appender.doAppend("acceptedEvent");
        assertEquals(1, appender.appended.size());
        assertEquals("acceptedEvent", appender.appended.get(0));
    }

    @Test
    public void testDoAppendWithExceptionInAppend_andErrorRepeatLimit() {
        // Subclass that throws from append()
        TestAppender appender = new TestAppender() {
            @Override
            protected void append(String eventObject) {
                throw new RuntimeException("boom");
            }
        };
        appender.start();

        // Invoke more times than ALLOWED_REPEATS (5) to test repeat limiting.
        for (int i = 0; i < 7; i++) {
            appender.doAppend("event" + i);
        }

        // No events should be recorded because each call fails.
        assertTrue(appender.appended.isEmpty());

        // Only ALLOWED_REPEATS error messages should be captured.
        assertEquals(5, appender.capturedErrors.size());
        for (String err : appender.capturedErrors) {
            assertTrue(err.startsWith("Appender [null] failed to append."));
        }
    }

    @Test
    public void testGuardPreventsReentry() {
        // Appender whose append() tries to re‑enter doAppend()
        TestAppender appender = new TestAppender() {
            @Override
            protected void append(String eventObject) {
                // Attempt to re‑enter – should be ignored because guard == true.
                TestAppender.this.doAppend(eventObject + "-reentry");
                // Record only the original event.
                appended.add(eventObject);
            }
        };
        appender.start();

        appender.doAppend("first");
        // Only the original call should be recorded.
        assertEquals(1, appender.appended.size());
        assertEquals("first", appender.appended.get(0));
    }

    @Test
    public void testFilterManagementAddClearAndList() {
        TestAppender appender = new TestAppender();
        AcceptFilter f1 = new AcceptFilter();
        DenyFilter f2 = new DenyFilter();

        appender.addFilter(f1);
        appender.addFilter(f2);
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, list.size());
        assertTrue(list.contains(f1));
        assertTrue(list.contains(f2));

        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    @Test
    public void testDoAppendWithNullEvent() {
        TestAppender appender = new TestAppender();
        appender.start();

        // No filter -> append should be called with null.
        appender.doAppend(null);
        assertEquals(1, appender.appended.size());
        assertNull(appender.appended.get(0));
    }

    @Test
    public void testGetFilterChainDecisionDirectly() {
        TestAppender appender = new TestAppender();
        AcceptFilter accept = new AcceptFilter();
        accept.start();
        appender.addFilter(accept);

        // Directly query the filter chain decision.
        FilterReply reply = appender.getFilterChainDecision("anyEvent");
        assertEquals(FilterReply.ACCEPT, reply);
    }
}
