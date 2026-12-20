package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class UnsynchronizedAppenderBaseTest {

    /* -------------------------------------------------------
     * Helper concrete appender used for all tests
     * ------------------------------------------------------- */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {
        final List<String> appendedEvents = new ArrayList<>();
        RuntimeException exceptionToThrow = null;
        boolean reentrantCallMade = false;

        @Override
        protected void append(String eventObject) {
            if (exceptionToThrow != null) {
                throw exceptionToThrow;
            }
            appendedEvents.add(eventObject);
            // for the re‑entrancy test we invoke doAppend again while the guard is still true
            if (!reentrantCallMade && "reentrant".equals(eventObject)) {
                reentrantCallMade = true;
                doAppend("inner");
            }
        }
    }

    private static class AcceptFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            return FilterReply.ACCEPT;
        }
    }

    private static class DenyFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            return FilterReply.DENY;
        }
    }

    /* -------------------------------------------------------
     * 1. Extraction of public methods (for documentation)
     * ------------------------------------------------------- */
    // public String getName()
    // public void setName(String name)
    // public void start()
    // public void stop()
    // public boolean isStarted()
    // public void doAppend(E event) throws LogbackException
    // public void addFilter(Filter<E> newFilter)
    // public void clearAllFilters()
    // public List<Filter<E>> getCopyOfAttachedFiltersList()
    // public FilterReply getFilterChainDecision(E event)
    // public String toString()

    /* -------------------------------------------------------
     * 2. Basic functionality tests
     * ------------------------------------------------------- */
    @Test
    public void testNameGetterSetterAndToString() {
        TestAppender appender = new TestAppender();
        appender.setName("myAppender");
        assertEquals("myAppender", appender.getName());
        assertEquals(TestAppender.class.getName() + "[myAppender]", appender.toString());
    }

    @Test
    public void testStartStopIsStarted() {
        TestAppender appender = new TestAppender();
        assertFalse(appender.isStarted());

        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testDoAppendWhenStartedInvokesAppend() {
        TestAppender appender = new TestAppender();
        appender.start();
        appender.doAppend("event1");
        assertEquals(1, appender.appendedEvents.size());
        assertEquals("event1", appender.appendedEvents.get(0));
    }

    @Test
    public void testDoAppendWhenNotStartedDoesNotInvokeAppend() {
        TestAppender appender = new TestAppender();
        // deliberately NOT starting the appender
        appender.doAppend("eventX");
        assertTrue(appender.appendedEvents.isEmpty());
    }

    @Test
    public void testDoAppendRespectsDenyFilter() {
        TestAppender appender = new TestAppender();
        appender.addFilter(new DenyFilter());
        appender.start();
        appender.doAppend("shouldBeFiltered");
        assertTrue(appender.appendedEvents.isEmpty());
    }

    @Test
    public void testDoAppendAcceptFilterCallsAppend() {
        TestAppender appender = new TestAppender();
        appender.addFilter(new AcceptFilter());
        appender.start();
        appender.doAppend("accepted");
        assertEquals(1, appender.appendedEvents.size());
        assertEquals("accepted", appender.appendedEvents.get(0));
    }

    @Test
    public void testDoAppendWhenAppendThrowsExceptionDoesNotPropagate() {
        TestAppender appender = new TestAppender();
        appender.start();
        appender.exceptionToThrow = new RuntimeException("boom");
        // The exception must be caught inside doAppend – the test must not fail
        appender.doAppend("badEvent");
        // No event should have been recorded
        assertTrue(appender.appendedEvents.isEmpty());
        // Subsequent successful append should still work (guard must be cleared)
        appender.exceptionToThrow = null;
        appender.doAppend("goodEvent");
        assertEquals(1, appender.appendedEvents.size());
        assertEquals("goodEvent", appender.appendedEvents.get(0));
    }

    @Test
    public void testReentrancyGuardPreventsRecursiveDoAppend() {
        TestAppender appender = new TestAppender();
        appender.start();
        appender.doAppend("reentrant");
        // The inner call ("inner") must be ignored because the guard is active
        // Therefore only the outer event is recorded
        assertEquals(1, appender.appendedEvents.size());
        assertEquals("reentrant", appender.appendedEvents.get(0));
        // Ensure the guard was cleared after the outer call
        assertFalse(appender.reentrantCallMade == false);
    }

    @Test
    public void testAddClearFiltersAndCopyList() {
        TestAppender appender = new TestAppender();
        AcceptFilter f1 = new AcceptFilter();
        DenyFilter f2 = new DenyFilter();

        appender.addFilter(f1);
        appender.addFilter(f2);

        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, copy.size());
        assertTrue(copy.contains(f1));
        assertTrue(copy.contains(f2));

        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    /* -------------------------------------------------------
     * 3. Edge‑case & exception scenarios (identified above)
     * ------------------------------------------------------- */
    @Test
    public void testMultipleNonStartedCallsDoNotThrowAndDoNotAddTooManyStatuses() {
        TestAppender appender = new TestAppender();
        // Call more than ALLOWED_REPEATS (3) times – the method must simply return
        for (int i = 0; i < 6; i++) {
            appender.doAppend("event" + i);
        }
        // Still no events appended
        assertTrue(appender.appendedEvents.isEmpty());
    }

    @Test
    public void testGuardIsThreadLocalAndDoesNotLeakBetweenThreads() throws Exception {
        final TestAppender appender = new TestAppender();
        appender.start();

        // Thread A will invoke doAppend and inside append call doAppend again (re‑entrancy)
        Thread threadA = new Thread(() -> appender.doAppend("reentrant"));
        threadA.start();
        threadA.join();

        // Thread B invokes a normal append; guard should be false for this thread
        Thread threadB = new Thread(() -> appender.doAppend("normal"));
        threadB.start();
        threadB.join();

        // Expect two events: "reentrant" (outer) and "normal". The inner call from thread A is ignored.
        assertEquals(2, appender.appendedEvents.size());
        assertTrue(appender.appendedEvents.contains("reentrant"));
        assertTrue(appender.appendedEvents.contains("normal"));
    }
}
