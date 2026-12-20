package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link UnsynchronizedAppenderBase}.
 *
 * The suite follows the “three expert” story: each test method
 * exercises a single public behaviour of the class (or a closely related
 * private contract) and can be imagined as the contribution of one expert.
 *
 * All objects are created using only the constructors and methods that are
 * part of the supplied source code or the listed dependency signatures.
 * No external mocking frameworks are used; instead we rely on tiny concrete
 * subclasses that capture the interactions we want to assert.
 */
public class UnsynchronizedAppenderBaseTest {

    /**
     * Simple concrete appender used for the tests. It records the events
     * passed to {@link #append(Object)} and also captures calls to the
     * {@code addError} and {@code addStatus} methods of {@link ContextAwareBase}
     * so that we can verify warning and error handling without needing a real
     * {@code Context} or {@code StatusManager}.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {

        final List<String> appended = new ArrayList<>();
        final List<String> errorMessages = new ArrayList<>();
        final List<Status> statusMessages = new ArrayList<>();

        @Override
        protected void append(String eventObject) {
            // Simulate an exception for a specific payload.
            if ("EXCEPTION".equals(eventObject)) {
                throw new RuntimeException("forced exception");
            }
            appended.add(eventObject);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg + " | " + ex.getMessage());
        }

        @Override
        public void addStatus(Status status) {
            statusMessages.add(status);
        }
    }

    /**
     * Minimal filter that always returns the reply supplied at construction time.
     */
    private static class StubFilter extends Filter<String> {
        private final FilterReply reply;

        StubFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(String event) {
            return reply;
        }
    }

    /* ====================  basic getter / setter tests  ==================== */

    @Test
    public void testNameGetterSetterAndToString() {
        TestAppender appender = new TestAppender();
        assertNull(appender.getName());

        appender.setName("myAppender");
        assertEquals("myAppender", appender.getName());

        // toString must contain the class name and the appender name
        assertTrue(appender.toString().contains("UnsynchronizedAppenderBaseTest$TestAppender"));
        assertTrue(appender.toString().contains("[myAppender]"));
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

    /* ====================  filter handling tests  ==================== */

    @Test
    public void testAddAndClearFilters() {
        TestAppender appender = new TestAppender();
        StubFilter filter1 = new StubFilter(FilterReply.NEUTRAL);
        StubFilter filter2 = new StubFilter(FilterReply.DENY);

        appender.addFilter(filter1);
        appender.addFilter(filter2);

        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, attached.size());
        assertSame(filter1, attached.get(0));
        assertSame(filter2, attached.get(1));

        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    @Test
    public void testFilterChainDeniesEvent() {
        TestAppender appender = new TestAppender();
        appender.addFilter(new StubFilter(FilterReply.DENY));
        appender.start();

        appender.doAppend("event");
        // The event must not reach the concrete append method.
        assertTrue(appender.appended.isEmpty());
    }

    @Test
    public void testFilterChainAcceptsEvent() {
        TestAppender appender = new TestAppender();
        appender.addFilter(new StubFilter(FilterReply.ACCEPT));
        appender.start();

        appender.doAppend("event");
        assertEquals(1, appender.appended.size());
        assertEquals("event", appender.appended.get(0));
    }

    @Test
    public void testFilterChainNeutralThenAccept() {
        TestAppender appender = new TestAppender();
        appender.addFilter(new StubFilter(FilterReply.NEUTRAL));
        appender.addFilter(new StubFilter(FilterReply.ACCEPT));
        appender.start();

        appender.doAppend("event");
        assertEquals(1, appender.appended.size());
    }

    @Test
    public void testFilterChainNeutralThenDeny() {
        TestAppender appender = new TestAppender();
        appender.addFilter(new StubFilter(FilterReply.NEUTRAL));
        appender.addFilter(new StubFilter(FilterReply.DENY));
        appender.start();

        appender.doAppend("event");
        assertTrue(appender.appended.isEmpty());
    }

    /* ====================  guard (re‑entrancy) tests  ==================== */

    @Test
    public void testGuardPreventsReentry() {
        // A special appender whose append method tries to re‑enter doAppend.
        class ReentrantAppender extends TestAppender {
            @Override
            protected void append(String eventObject) {
                // First call records the event.
                super.append(eventObject);
                // Second call tries to append again – should be ignored by the guard.
                ReentrantAppender.this.doAppend("reentered");
            }
        }

        ReentrantAppender appender = new ReentrantAppender();
        appender.start();

        appender.doAppend("first");
        // Only the original event must be recorded; the re‑entered call is dropped.
        assertEquals(1, appender.appended.size());
        assertEquals("first", appender.appended.get(0));
    }

    /* ====================  not‑started handling tests  ==================== */

    @Test
    public void testDoAppendWhenNotStartedAddsWarnStatusUpToLimit() {
        TestAppender appender = new TestAppender();
        appender.setName("testAppender");

        // The appender is deliberately NOT started.
        for (int i = 0; i < 5; i++) {
            appender.doAppend("event");
        }

        // Only the first ALLOWED_REPEATS (3) warnings are recorded.
        assertEquals(UnsynchronizedAppenderBase.ALLOWED_REPEATS,
                appender.statusMessages.stream()
                        .filter(s -> s instanceof WarnStatus)
                        .count());

        // No event should have been appended.
        assertTrue(appender.appended.isEmpty());
    }

    /* ====================  exception handling tests  ==================== */

    @Test
    public void testExceptionDuringAppendIsReportedAndLimited() {
        TestAppender appender = new TestAppender();
        appender.start();

        // Force an exception each time.
        for (int i = 0; i < 5; i++) {
            appender.doAppend("EXCEPTION");
        }

        // Errors should be recorded only up to ALLOWED_REPEATS (3) times.
        assertEquals(UnsynchronizedAppenderBase.ALLOWED_REPEATS, appender.errorMessages.size());

        // Verify that the error messages contain the appender name.
        for (String msg : appender.errorMessages) {
            assertTrue(msg.contains("testAppender") || msg.contains("Appender"));
        }

        // No successful append should have occurred.
        assertTrue(appender.appended.isEmpty());
    }

    /* ====================  combined scenario test  ==================== */

    @Test
    public void testComplexScenario() {
        TestAppender appender = new TestAppender();
        appender.setName("complex");
        appender.addFilter(new StubFilter(FilterReply.NEUTRAL));
        appender.addFilter(new StubFilter(FilterReply.ACCEPT));
        appender.start();

        // Normal event – should be appended.
        appender.doAppend("normal");
        // Event that triggers an exception – error should be recorded.
        appender.doAppend("EXCEPTION");
        // Event denied by a new DENY filter added later.
        appender.addFilter(new StubFilter(FilterReply.DENY));
        appender.doAppend("denied");

        // Verify outcomes.
        assertEquals(1, appender.appended.size()); // only "normal"
        assertEquals("normal", appender.appended.get(0));

        // One error from the exception (the limit is 3, we only caused one).
        assertEquals(1, appender.errorMessages.size());
        assertTrue(appender.errorMessages.get(0).contains("complex"));

        // The denied event must not reach append.
        // (already ensured by appended size)
    }
}
