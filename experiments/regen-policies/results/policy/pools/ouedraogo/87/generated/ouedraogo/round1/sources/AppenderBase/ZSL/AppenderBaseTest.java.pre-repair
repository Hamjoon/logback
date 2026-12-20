package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Unit tests for {@link AppenderBase}.
 *
 * The tests use a concrete subclass {@link TestAppender} that records calls to
 * {@code addStatus} and {@code addError} so that the internal behaviour of
 * {@code doAppend} can be verified without needing the full Logback runtime
 * (no real {@code Context} or {@code StatusManager} is required).
 */
public class AppenderBaseTest {

    /**
     * Simple concrete implementation of {@link AppenderBase} that records
     * internal events for verification.
     */
    private static class TestAppender extends AppenderBase<String> {
        final List<Status> capturedStatus = new ArrayList<>();
        final List<String> capturedErrors = new ArrayList<>();
        int appendInvocations = 0;
        boolean failInAppend = false;
        // used for re‑entrancy test
        boolean callDoAppendFromAppend = false;

        @Override
        protected void append(String eventObject) {
            appendInvocations++;
            if (callDoAppendFromAppend) {
                // Attempt a re‑entrant call; it should be ignored because of the guard.
                super.doAppend(eventObject);
            }
            if (failInAppend) {
                throw new RuntimeException("forced failure");
            }
        }

        @Override
        public void addStatus(Status status) {
            capturedStatus.add(status);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // Record the message (the throwable is not needed for the assertions)
            capturedErrors.add(msg);
        }

        @Override
        public void addError(String msg) {
            capturedErrors.add(msg);
        }
    }

    /**
     * Simple {@link Filter} implementation that returns a pre‑configured
     * {@link FilterReply}.
     */
    private static class TestFilter extends Filter<String> {
        private final FilterReply reply;

        TestFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(String event) {
            return reply;
        }

        // LifeCycle methods – they are not used by the current tests but must be present.
        @Override
        public void start() { /* no‑op */ }

        @Override
        public void stop() { /* no‑op */ }

        @Override
        public boolean isStarted() { return true; }
    }

    @Test
    public void testNameGetterSetterAndToString() {
        TestAppender appender = new TestAppender();
        assertNull(appender.getName());

        String name = "MyAppender";
        appender.setName(name);
        assertEquals(name, appender.getName());

        // toString should contain the class name and the appender name
        String toString = appender.toString();
        assertTrue(toString.contains(TestAppender.class.getName()));
        assertTrue(toString.contains(name));
    }

    @Test
    public void testStartStopLifecycle() {
        TestAppender appender = new TestAppender();
        assertFalse(appender.isStarted());

        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testDoAppendWhenNotStartedAddsWarnStatusUpToAllowedRepeats() {
        TestAppender appender = new TestAppender();
        appender.setName("NotStartedAppender");

        // The appender is deliberately NOT started.
        for (int i = 0; i < 7; i++) {
            appender.doAppend("event-" + i);
        }

        // The implementation allows at most 5 status messages.
        assertEquals(5, appender.capturedStatus.size());

        // Each status must be a WarnStatus with the expected text.
        for (Status status : appender.capturedStatus) {
            assertTrue(status instanceof WarnStatus);
            assertTrue(status.getMessage().contains("Attempted to append to non started appender"));
        }

        // No actual append should have been performed.
        assertEquals(0, appender.appendInvocations);
    }

    @Test
    public void testGuardPreventsReEntrantDoAppend() {
        TestAppender appender = new TestAppender();
        appender.setName("GuardTest");
        appender.start();

        // Enable the re‑entrant call inside append().
        appender.callDoAppendFromAppend = true;

        appender.doAppend("event");

        // The outer call invokes append once; the inner call is ignored because of the guard.
        assertEquals(1, appender.appendInvocations);
    }

    @Test
    public void testFilterDenyStopsAppendInvocation() {
        TestAppender appender = new TestAppender();
        appender.setName("DenyFilterAppender");
        appender.start();

        // Add a filter that always returns DENY.
        appender.addFilter(new TestFilter(FilterReply.DENY));

        appender.doAppend("event");

        // Append should never be called because the filter denies the event.
        assertEquals(0, appender.appendInvocations);
    }

    @Test
    public void testFilterAcceptAllowsAppendInvocation() {
        TestAppender appender = new TestAppender();
        appender.setName("AcceptFilterAppender");
        appender.start();

        // Add a filter that returns ACCEPT.
        appender.addFilter(new TestFilter(FilterReply.ACCEPT));

        appender.doAppend("event");

        // Append must be called exactly once.
        assertEquals(1, appender.appendInvocations);
    }

    @Test
    public void testExceptionDuringAppendAddsErrorUpToAllowedRepeats() {
        TestAppender appender = new TestAppender();
        appender.setName("ExceptionAppender");
        appender.start();

        // Configure the appender to throw an exception from append().
        appender.failInAppend = true;

        for (int i = 0; i < 7; i++) {
            appender.doAppend("event-" + i);
        }

        // The implementation limits error reporting to 5 repetitions.
        assertEquals(5, appender.capturedErrors.size());

        // Each error message must contain the appender name.
        for (String msg : appender.capturedErrors) {
            assertTrue(msg.contains("Appender [ExceptionAppender] failed to append."));
        }

        // Even though append threw, the invocation counter still increments.
        assertEquals(7, appender.appendInvocations);
    }

    @Test
    public void testFilterManagementMethods() {
        TestAppender appender = new TestAppender();
        appender.start();

        TestFilter filter1 = new TestFilter(FilterReply.NEUTRAL);
        TestFilter filter2 = new TestFilter(FilterReply.ACCEPT);

        // Add filters
        appender.addFilter(filter1);
        appender.addFilter(filter2);

        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, attached.size());
        assertTrue(attached.contains(filter1));
        assertTrue(attached.contains(filter2));

        // Clear filters and verify the list is empty
        appender.clearAllFilters();
        attached = appender.getCopyOfAttachedFiltersList();
        assertTrue(attached.isEmpty());
    }

    @Test
    public void testGetFilterChainDecision() {
        TestAppender appender = new TestAppender();
        appender.start();

        // First filter denies, second accepts – the decision should be DENY.
        TestFilter denyFilter = new TestFilter(FilterReply.DENY);
        TestFilter acceptFilter = new TestFilter(FilterReply.ACCEPT);
        appender.addFilter(denyFilter);
        appender.addFilter(acceptFilter);

        FilterReply decision = appender.getFilterChainDecision("anyEvent");
        assertEquals(FilterReply.DENY, decision);

        // Remove the deny filter and verify the decision becomes ACCEPT.
        appender.clearAllFilters();
        appender.addFilter(acceptFilter);
        decision = appender.getFilterChainDecision("anyEvent");
        assertEquals(FilterReply.ACCEPT, decision);
    }
}
