package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class UnsynchronizedAppenderBase_doAppend_Test {

    private TestAppender appender;

    /**
     * Appender that calls doAppend recursively to test the guard.
     */
    private static class RecursiveAppender extends TestAppender {

        @Override
        protected void append(String eventObject) {
            // invoke doAppend again – the guard should stop the inner call
            super.doAppend(eventObject + "-inner");
            // record the outer event only
            appended.add(eventObject);
        }
    }

    /* --------------------------------------------------------------------- *
     * Helper concrete appender used throughout the tests.
     * --------------------------------------------------------------------- */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {

        final List<String> appended = new ArrayList<>();

        final List<Status> warnedStatuses = new ArrayList<>();

        String errorMessage;

        Throwable errorCause;

        int errorCount = 0;

        @Override
        protected void append(String eventObject) {
            appended.add(eventObject);
        }

        // The ContextAware interface defines these methods as public,
        // therefore they must be public here as well.
        @Override
        public void addError(String msg, Throwable ex) {
            errorMessage = msg;
            errorCause = ex;
            errorCount++;
        }

        @Override
        public void addStatus(Status status) {
            if (status instanceof WarnStatus) {
                warnedStatuses.add(status);
            }
        }
    }

    /**
     * Appender whose {@code append} always throws – used for exception‑repeat tests.
     */
    private static class FaultyAppender extends TestAppender {

        @Override
        protected void append(String eventObject) {
            throw new IllegalStateException("boom");
        }
    }

    /**
     * Appender that throws from {@code getFilterChainDecision}.
     */
    private static class FilterExceptionAppender extends TestAppender {

        @Override
        public FilterReply getFilterChainDecision(String event) {
            throw new RuntimeException("filter failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
        // give the appender a name so that status messages are meaningful
        appender.setName("test");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /* --------------------------------------------------------------------- *
     * Reflection helper – used to read private int fields.
     * --------------------------------------------------------------------- */
    private static int getIntField(Object target, String fieldName) throws Exception {
        Field f = UnsynchronizedAppenderBase.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getInt(target);
    }

    @Test
    void doAppend_whenNotStarted_addsWarnStatusAndReturns() {
        // Guard: appender is NOT started
        assertFalse(appender.isStarted());
        appender.doAppend("msg");
        // No event should be appended
        assertTrue(appender.appended.isEmpty(), "No event should be processed when appender is not started");
        // Exactly one WarnStatus should have been recorded
        assertEquals(1, appender.warnedStatuses.size(), "A WarnStatus should be added when appending to a non‑started appender");
    }

    @Test
    void doAppend_whenStartedAndFilterDenies_eventIsDiscarded() {
        // Start the appender
        appender.start();
        assertTrue(appender.isStarted());
        // Mock a filter that always returns DENY
        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = mock(Filter.class);
        when(denyFilter.decide("msg")).thenReturn(FilterReply.DENY);
        appender.addFilter(denyFilter);
        appender.doAppend("msg");
        // Event must not be appended
        assertTrue(appender.appended.isEmpty(), "Event should be discarded when filter chain returns DENY");
        // No error or warning should be recorded
        assertEquals(0, appender.warnedStatuses.size());
        assertEquals(0, appender.errorCount);
    }

    @Test
    void doAppend_whenAppendThrowsException_addErrorIsRecorded() {
        // Create an appender whose append method throws
        TestAppender faulty = new TestAppender() {

            @Override
            protected void append(String eventObject) {
                throw new IllegalStateException("boom");
            }
        };
        faulty.setName("faulty");
        faulty.start();
        faulty.doAppend("msg");
        // No event should be recorded
        assertTrue(faulty.appended.isEmpty());
        // Error should be recorded once
        assertEquals(1, faulty.errorCount, "Appender should record an error when append() throws");
        assertNotNull(faulty.errorMessage);
        assertTrue(faulty.errorMessage.contains("failed to append"));
        assertNotNull(faulty.errorCause);
        assertTrue(faulty.errorCause instanceof IllegalStateException);
    }

    @Test
    void doAppend_guardPreventsReentry() {
        RecursiveAppender recursive = new RecursiveAppender();
        recursive.setName("recursive");
        recursive.start();
        recursive.doAppend("outer");
        // The recursive call should have been blocked by the guard,
        // therefore only the outer event is recorded.
        assertEquals(1, recursive.appended.size(), "Only the outer event should be appended because the inner call is blocked by the guard");
        assertEquals("outer", recursive.appended.get(0));
        // No warning or error should be emitted
        assertTrue(recursive.warnedStatuses.isEmpty());
        assertEquals(0, recursive.errorCount);
    }

    @ParameterizedTest(name = "Not‑started repeat {0}")
    @ValueSource(ints = { 1, 2, 3, 4 })
    void doAppend_notStarted_statusRepeatLimit(int callNumber) throws Exception {
        // The appender stays NOT started.
        for (int i = 1; i <= callNumber; i++) {
            appender.doAppend("msg-" + i);
        }
        // The guard is irrelevant here – we only check the number of warnings.
        int expectedWarnings = Math.min(callNumber, TestAppender.ALLOWED_REPEATS);
        assertEquals(expectedWarnings, appender.warnedStatuses.size(), "WarnStatus count must respect the repeat limit (first three calls)");
    }

    @ParameterizedTest(name = "Exception repeat {0}")
    @ValueSource(ints = { 1, 2, 3, 4 })
    void doAppend_appendThrowsException_repeatLimit(int callNumber) throws Exception {
        FaultyAppender faulty = new FaultyAppender();
        faulty.setName("faulty");
        faulty.start();
        for (int i = 1; i <= callNumber; i++) {
            faulty.doAppend("msg-" + i);
        }
        // No events should be recorded.
        assertTrue(faulty.appended.isEmpty());
        int expectedErrors = Math.min(callNumber, TestAppender.ALLOWED_REPEATS);
        assertEquals(expectedErrors, faulty.errorCount, "Error logging must respect the repeat limit (first three exceptions)");
    }

    @Test
    void doAppend_guardAlreadySet_earlyExit() throws Exception {
        // Put the guard flag to TRUE via reflection.
        Field guardField = UnsynchronizedAppenderBase.class.getDeclaredField("guard");
        guardField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> guard = (ThreadLocal<Boolean>) guardField.get(appender);
        guard.set(Boolean.TRUE);
        // The guard check is the first statement – the method should return immediately.
        appender.doAppend("event12");
        // No event must be appended.
        assertTrue(appender.appended.isEmpty(), "append() must not be invoked when guard is already TRUE");
        // The guard must stay TRUE because the method returns before the finally block.
        assertTrue(Boolean.TRUE.equals(guard.get()), "Guard flag must remain TRUE after early exit");
    }

    @Test
    void doAppend_nullEvent_isHandledGracefully() throws Exception {
        appender.start();
        assertTrue(appender.isStarted());
        appender.doAppend(null);
        // The concrete appender records the received value (null) in its list.
        assertEquals(1, appender.appended.size(), "append(null) should be invoked exactly once");
        assertNull(appender.appended.get(0));
        // Guard must be cleared – we verify via reflection.
        Field guardField = UnsynchronizedAppenderBase.class.getDeclaredField("guard");
        guardField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> guard = (ThreadLocal<Boolean>) guardField.get(appender);
        assertEquals(Boolean.FALSE, guard.get(), "Guard flag must be FALSE after method returns, even for null events");
    }

    @Test
    void doAppend_filterAccept_eventIsAppended() {
        appender.start();
        @SuppressWarnings("unchecked")
        Filter<String> acceptFilter = mock(Filter.class);
        when(acceptFilter.decide("event13")).thenReturn(FilterReply.ACCEPT);
        appender.addFilter(acceptFilter);
        appender.doAppend("event13");
        assertEquals(1, appender.appended.size(), "Event must be appended when filter returns ACCEPT");
        assertEquals("event13", appender.appended.get(0));
        assertTrue(appender.warnedStatuses.isEmpty());
        assertEquals(0, appender.errorCount);
    }

    @Test
    void doAppend_exceptionClearsGuard() throws Exception {
        FaultyAppender faulty = new FaultyAppender();
        faulty.setName("faulty");
        faulty.start();
        faulty.doAppend("event14");
        // Guard must be FALSE after the exception – verify via reflection.
        Field guardField = UnsynchronizedAppenderBase.class.getDeclaredField("guard");
        guardField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> guard = (ThreadLocal<Boolean>) guardField.get(faulty);
        assertEquals(Boolean.FALSE, guard.get(), "Guard flag must be cleared in the finally block even when an exception occurs");
    }

    @Test
    void doAppend_successfulAppend_doesNotIncrementExceptionCount() throws Exception {
        appender.start();
        int before = getIntField(appender, "exceptionCount");
        appender.doAppend("event15");
        int after = getIntField(appender, "exceptionCount");
        assertEquals(0, before, "exceptionCount should start at 0");
        assertEquals(0, after, "exceptionCount must stay unchanged after a successful append");
    }

    @Test
    void doAppend_startedDoesNotTouchStatusRepeatCount() throws Exception {
        appender.start();
        int before = getIntField(appender, "statusRepeatCount");
        appender.doAppend("event16");
        int after = getIntField(appender, "statusRepeatCount");
        assertEquals(0, before, "statusRepeatCount should be 0 before first started call");
        assertEquals(0, after, "statusRepeatCount must remain unchanged when appender is started");
    }

    @ParameterizedTest(name = "Filter‑chain exception repeat {0}")
    @ValueSource(ints = { 1, 2, 3, 4 })
    void doAppend_filterChainException_repeatLimit(int callNumber) throws Exception {
        FilterExceptionAppender app = new FilterExceptionAppender();
        app.setName("filterFail");
        app.start();
        for (int i = 1; i <= callNumber; i++) {
            app.doAppend("eventF" + i);
        }
        int expectedErrors = Math.min(callNumber, TestAppender.ALLOWED_REPEATS);
        assertEquals(expectedErrors, app.errorCount, "Error logging from filter‑chain exception must respect the repeat limit");
    }
}
