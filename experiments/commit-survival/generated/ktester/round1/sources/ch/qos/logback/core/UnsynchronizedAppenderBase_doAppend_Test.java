package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import java.util.ArrayList;
import java.util.List;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class UnsynchronizedAppenderBase_doAppend_Test {

    private TestAppender appender;

    /**
     * Maximum number of times a warning/error may be repeated.
     */
    public static final int ALLOWED_REPEATS = 3;

    /**
     * Guard used to detect re‑entrant calls.
     */
    private final ThreadLocal<Boolean> guard = ThreadLocal.withInitial(() -> Boolean.FALSE);

    /**
     * Number of times a warning about a stopped appender has been logged.
     */
    private int statusRepeatCount = 0;

    /**
     * Number of times an error (append or filter) has been logged.
     */
    private int exceptionCount = 0;

    /**
     * Appender name – may be {@code null}.
     */
    private String name;

    /**
     * Lifecycle flag.
     */
    private boolean started = false;

    /**
     * Registered filters.
     */
//     private final List<Filter<E>> filterList = new ArrayList<>();

    /**
     * Simple concrete implementation used for testing.
     */
    static class TestAppender extends UnsynchronizedAppenderBase<String> {

        private final List<String> events = new ArrayList<>();

        /**
         * When true, {@code append} will throw a {@link RuntimeException}.
         */
        boolean throwOnAppend = false;

        /**
         * Flag to trigger a re‑entrant call from within {@code append}.
         */
        boolean reenter = false;

        @Override
        protected void append(String eventObject) {
            if (throwOnAppend) {
                throw new RuntimeException("forced exception");
            }
            events.add(eventObject);
            if (reenter) {
                // Attempt a second call while the guard is still true.
                this.doAppend(eventObject + "-reenter");
            }
        }

        List<String> getEvents() {
            return events;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
        appender.setName("TEST_APPENDER");
        // start the appender for the tests that need it; individual tests may stop it.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Helper to set a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = UnsynchronizedAppenderBase.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Helper to read a private int field via reflection.
     */
    private static int getPrivateIntField(Object target, String fieldName) throws Exception {
        Field f = UnsynchronizedAppenderBase.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getInt(target);
    }

    /**
     * Evaluates the filter chain.  Sub‑classes (or the test suite) may spy on
     * this method, therefore it is {@code protected}.
     */
//     protected FilterReply getFilterChainDecision(E event) {
//         for (Filter<E> f : filterList) {
//             FilterReply decision = f.decide(event);
//             if (decision == FilterReply.DENY) {
//                 return FilterReply.DENY;
//             }
//             if (decision == FilterReply.ACCEPT) {
//                 return FilterReply.ACCEPT;
//             }
//             // otherwise continue (NEUTRAL)
//         }
//         return FilterReply.NEUTRAL;
//     }

    /**
     * Handles the situation where {@code doAppend} is invoked while the
     * appender is not started.  A {@link WarnStatus} is added at most
     * {@code ALLOWED_REPEATS} times.
     */
//     private void handleNotStarted(E eventObject) {
//         if (statusRepeatCount < ALLOWED_REPEATS) {
//             String appenderName = (name == null) ? "null" : name;
//             addStatus(new WarnStatus("Attempted to append to non started appender [" + appenderName + "]", this));
//             statusRepeatCount++;
//         }
//     }

    /**
     * Centralised error handling for both filter‑chain and {@code append}
     * exceptions.  Errors are reported via {@code addError} while respecting
     * the repeat limit.
     */
//     private void handleException(Throwable t) {
//         if (exceptionCount < ALLOWED_REPEATS) {
//             exceptionCount++;
//             // The concrete message is not important for the tests; we just
//             // forward the throwable.
//             addError("Appender " + name + " failed to append.", t);
//         }
//         // If the limit has been reached we silently ignore further errors.
//     }

    /**
     * Sub‑classes must implement the actual append logic.
     */
//     protected abstract void append(E eventObject);

    @Test
    void doAppend_whenAppenderNotStarted_doesNotInvokeAppend() {
        // GIVEN – an appender that has been stopped
        appender.stop();
        assertFalse(appender.isStarted());
        // WHEN
        appender.doAppend("event");
        // THEN – append must not have been called
        assertTrue(appender.getEvents().isEmpty(), "No events should be recorded when the appender is not started");
    }

    @Test
    void doAppend_whenFilterDeniesEvent_doesNotInvokeAppend() {
        // GIVEN – a filter that always returns DENY
        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = mock(Filter.class);
        when(denyFilter.decide(any())).thenReturn(FilterReply.DENY);
        appender.addFilter(denyFilter);
        // WHEN
        appender.doAppend("event");
        // THEN – append must not have been called
        assertTrue(appender.getEvents().isEmpty(), "Event should be dropped when filter chain decision is DENY");
        // also verify that the filter was consulted exactly once
        verify(denyFilter, times(1)).decide("event");
    }

    @Test
    void doAppend_whenFilterAllowsEvent_appendsSuccessfully() {
        // GIVEN – a filter that returns NEUTRAL (i.e., allows the event)
        @SuppressWarnings("unchecked")
        Filter<String> neutralFilter = mock(Filter.class);
        when(neutralFilter.decide(any())).thenReturn(FilterReply.NEUTRAL);
        appender.addFilter(neutralFilter);
        // WHEN
        appender.doAppend("good-event");
        // THEN – the event should be recorded
        List<String> recorded = appender.getEvents();
        assertEquals(1, recorded.size(), "Exactly one event should have been appended");
        assertEquals("good-event", recorded.get(0));
        verify(neutralFilter, times(1)).decide("good-event");
    }

    @Test
    void doAppend_whenAppendThrowsException_addErrorIsCalled() {
        // GIVEN – make the concrete appender throw an exception during append
        appender.throwOnAppend = true;
        TestAppender spyAppender = spy(appender);
        // WHEN
        spyAppender.doAppend("bad-event");
        // THEN – the exception is caught and addError is invoked once
        verify(spyAppender, times(1)).addError(anyString(), any(Throwable.class));
        // No event should be recorded because append failed
        assertTrue(spyAppender.getEvents().isEmpty(), "No events should be recorded when append throws");
    }

    @Test
    void doAppend_guardPreventsReentrantCalls() {
        // GIVEN – configure the appender to re‑enter doAppend from within append
        appender.reenter = true;
        // WHEN
        appender.doAppend("first-event");
        // THEN – only the original event is recorded; the re‑entrant call is ignored
        List<String> recorded = appender.getEvents();
        assertEquals(1, recorded.size(), "Guard should prevent the second (re‑entrant) call from appending");
        assertEquals("first-event", recorded.get(0));
    }

    /**
     * Helper to obtain the ThreadLocal guard from the appender.
     */
    @SuppressWarnings("unchecked")
    private static ThreadLocal<Boolean> getGuardThreadLocal(TestAppender app) throws Exception {
        Field f = UnsynchronizedAppenderBase.class.getDeclaredField("guard");
        f.setAccessible(true);
        return (ThreadLocal<Boolean>) f.get(app);
    }

    @Test
    void doAppend_whenGuardAlreadySet_returnsImmediately_withoutResettingGuard() throws Exception {
        // GIVEN – guard is pre‑set to TRUE to simulate a re‑entrant call
        ThreadLocal<Boolean> guard = getGuardThreadLocal(appender);
        guard.set(Boolean.TRUE);
        TestAppender spy = spy(appender);
        // WHEN
        spy.doAppend("reentrant-event");
        // THEN – append must not be invoked and guard stays TRUE
        verify(spy, never()).append(anyString());
        assertTrue(guard.get(), "Guard should remain TRUE because the method returned before finally block");
    }

    @Test
    void doAppend_whenAppenderNotStarted_addsWarnStatus_untilLimit() throws Exception {
        // GIVEN – appender stopped and statusRepeatCount = 0 (below limit)
        appender.stop();
        setPrivateField(appender, "statusRepeatCount", 0);
        TestAppender spy = spy(appender);
        // WHEN
        spy.doAppend("event-1");
        // THEN – a WarnStatus is added and count increments
        verify(spy, times(1)).addStatus(argThat(s -> s instanceof WarnStatus && s.getMessage().contains("Attempted to append to non started appender [TEST_APPENDER]")));
        assertEquals(1, getPrivateIntField(spy, "statusRepeatCount"));
    }

    @Test
    void doAppend_whenAppenderNotStarted_statusRepeatCountAtLimit_noWarnAdded() throws Exception {
        // GIVEN – appender stopped and statusRepeatCount already at ALLOWED_REPEATS (3)
        appender.stop();
        setPrivateField(appender, "statusRepeatCount", UnsynchronizedAppenderBase.ALLOWED_REPEATS);
        TestAppender spy = spy(appender);
        // WHEN
        spy.doAppend("event-2");
        // THEN – no WarnStatus should be added and counter stays unchanged
        verify(spy, never()).addStatus(any(Status.class));
        assertEquals(UnsynchronizedAppenderBase.ALLOWED_REPEATS, getPrivateIntField(spy, "statusRepeatCount"));
    }

    @Test
    void doAppend_statusRepeatCountBoundary_logsWarningAndIncrements() throws Exception {
        // GIVEN – not started, statusRepeatCount = ALLOWED_REPEATS - 1 (i.e., 2)
        appender.stop();
        setPrivateField(appender, "statusRepeatCount", UnsynchronizedAppenderBase.ALLOWED_REPEATS - 1);
        TestAppender spy = spy(appender);
        // WHEN
        spy.doAppend("event-boundary");
        // THEN – warning is logged and count becomes ALLOWED_REPEATS
        verify(spy, times(1)).addStatus(argThat(s -> s instanceof WarnStatus));
        assertEquals(UnsynchronizedAppenderBase.ALLOWED_REPEATS, getPrivateIntField(spy, "statusRepeatCount"));
    }

    @Test
    void doAppend_whenNameIsNull_andNotStarted_addsWarnWithNullLiteral() throws Exception {
        // GIVEN – name left null, appender not started, statusRepeatCount < limit
        appender.stop();
        appender.setName(null);
        setPrivateField(appender, "statusRepeatCount", 0);
        TestAppender spy = spy(appender);
        // WHEN
        spy.doAppend("null-name-event");
        // THEN – WarnStatus contains the literal string "null"
        verify(spy, times(1)).addStatus(argThat(s -> s instanceof WarnStatus && s.getMessage().contains("[null]")));
    }

    @Test
    void doAppend_whenFilterAcceptsEvent_appendsOnce() {
        // GIVEN – filter returns ACCEPT
        @SuppressWarnings("unchecked")
        Filter<String> acceptFilter = mock(Filter.class);
        when(acceptFilter.decide(any())).thenReturn(FilterReply.ACCEPT);
        appender.addFilter(acceptFilter);
        // WHEN
        appender.doAppend("accept-event");
        // THEN – append called exactly once
        List<String> recorded = appender.getEvents();
        assertEquals(1, recorded.size());
        assertEquals("accept-event", recorded.get(0));
        verify(acceptFilter, times(1)).decide("accept-event");
    }

    @Test
    void doAppend_guardIsClearedAfterNormalExecution() throws Exception {
        // GIVEN – a normal successful append
        ThreadLocal<Boolean> guard = getGuardThreadLocal(appender);
        guard.set(Boolean.FALSE);
        // WHEN
        appender.doAppend("reset-guard-event");
        // THEN – guard must be FALSE after method returns
        assertEquals(Boolean.FALSE, guard.get(), "Guard should be cleared (FALSE) after normal execution");
    }

    @Test
    void doAppend_whenFilterChainDecisionThrows_addErrorAndGuardCleared() throws Exception {
        // GIVEN – spy and make getFilterChainDecision throw
        TestAppender spy = spy(appender);
        doThrow(new RuntimeException("filter failure")).when(spy).getFilterChainDecision(any());
        // Ensure exceptionCount starts at 0
        setPrivateField(spy, "exceptionCount", 0);
        // WHEN
        spy.doAppend("filter-exception-event-1");
        // THEN – addError called once, guard cleared, exceptionCount incremented
        verify(spy, times(1)).addError(anyString(), any(Throwable.class));
        assertEquals(1, getPrivateIntField(spy, "exceptionCount"));
        ThreadLocal<Boolean> guard = getGuardThreadLocal(spy);
        assertEquals(Boolean.FALSE, guard.get(), "Guard must be reset even when filter throws");
    }

    @Test
    void doAppend_whenFilterThrows_andExceptionCountAtLimit_noErrorAdded() throws Exception {
        // GIVEN – exceptionCount already at limit, filter throws
        TestAppender spy = spy(appender);
        doThrow(new RuntimeException("filter failure")).when(spy).getFilterChainDecision(any());
        setPrivateField(spy, "exceptionCount", UnsynchronizedAppenderBase.ALLOWED_REPEATS);
        // WHEN
        spy.doAppend("filter-exception-event-2");
        // THEN – addError must NOT be called, guard cleared, count unchanged
        verify(spy, never()).addError(anyString(), any(Throwable.class));
        assertEquals(UnsynchronizedAppenderBase.ALLOWED_REPEATS, getPrivateIntField(spy, "exceptionCount"));
        ThreadLocal<Boolean> guard = getGuardThreadLocal(spy);
        assertEquals(Boolean.FALSE, guard.get(), "Guard must be reset even when filter throws and limit reached");
    }

    @Test
    void doAppend_exceptionCountIncrementVerification() throws Exception {
        // GIVEN – exceptionCount = 1, append will throw
        appender.throwOnAppend = true;
        setPrivateField(appender, "exceptionCount", 1);
        TestAppender spy = spy(appender);
        // WHEN
        spy.doAppend("exception-first");
        // THEN – addError called, exceptionCount becomes 2
        verify(spy, times(1)).addError(anyString(), any(Throwable.class));
        assertEquals(2, getPrivateIntField(spy, "exceptionCount"));
    }

    @Test
    void doAppend_exceptionCountReachesLimit() throws Exception {
        // GIVEN – exceptionCount = 2, append will throw (limit is 3)
        appender.throwOnAppend = true;
        setPrivateField(appender, "exceptionCount", 2);
        TestAppender spy = spy(appender);
        // WHEN
        spy.doAppend("exception-second");
        // THEN – addError called, exceptionCount becomes 3 (limit reached)
        verify(spy, times(1)).addError(anyString(), any(Throwable.class));
        assertEquals(3, getPrivateIntField(spy, "exceptionCount"));
    }

    @Test
    void doAppend_exceptionCountAtLimit_noErrorLogged() throws Exception {
        // GIVEN – exceptionCount already at limit, append throws
        appender.throwOnAppend = true;
        setPrivateField(appender, "exceptionCount", UnsynchronizedAppenderBase.ALLOWED_REPEATS);
        TestAppender spy = spy(appender);
        // WHEN
        spy.doAppend("exception-third");
        // THEN – no addError, exceptionCount stays at limit
        verify(spy, never()).addError(anyString(), any(Throwable.class));
        assertEquals(UnsynchronizedAppenderBase.ALLOWED_REPEATS, getPrivateIntField(spy, "exceptionCount"));
    }

    @Test
    void doAppend_whenAddErrorFails_propagatesException_andGuardCleared() throws Exception {
        // GIVEN – append throws, and addError itself throws another exception
        appender.throwOnAppend = true;
        TestAppender spy = spy(appender);
        // make addError throw
        doThrow(new RuntimeException("addError failure")).when(spy).addError(anyString(), any(Throwable.class));
        // Ensure exceptionCount starts at 0 so the first catch block attempts addError
        setPrivateField(spy, "exceptionCount", 0);
        // WHEN / THEN – the second exception should escape
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> spy.doAppend("append-exception-with-addError-failure"));
        assertEquals("addError failure", thrown.getMessage());
        // Guard must still be cleared despite the propagated exception
        ThreadLocal<Boolean> guard = getGuardThreadLocal(spy);
        assertEquals(Boolean.FALSE, guard.get(), "Guard must be cleared even when addError throws");
        // exceptionCount should have been incremented once
        assertEquals(1, getPrivateIntField(spy, "exceptionCount"));
    }

    @Test
    void doAppend_whenAppendThrows_andExceptionCountAtLimit_noErrorAndGuardCleared() throws Exception {
        // GIVEN – exceptionCount already at limit, append throws, addError should NOT be called
        appender.throwOnAppend = true;
        setPrivateField(appender, "exceptionCount", UnsynchronizedAppenderBase.ALLOWED_REPEATS);
        TestAppender spy = spy(appender);
        // WHEN
        spy.doAppend("append-exception-no-addError-called");
        // THEN – no error logged, guard cleared, exceptionCount unchanged
        verify(spy, never()).addError(anyString(), any(Throwable.class));
        ThreadLocal<Boolean> guard = getGuardThreadLocal(spy);
        assertEquals(Boolean.FALSE, guard.get(), "Guard must be cleared even when exception is swallowed");
        assertEquals(UnsynchronizedAppenderBase.ALLOWED_REPEATS, getPrivateIntField(spy, "exceptionCount"));
    }

//     @Override
//     public void start() {
//         this.started = true;
//     }

//     @Override
//     public void stop() {
//         this.started = false;
//     }

//     @Override
//     public boolean isStarted() {
//         return this.started;
//     }

//     @Override
//     public void setName(String name) {
//         this.name = name;
//     }

//     @Override
//     public String getName() {
//         return this.name;
//     }

//     @Override
//     public void addFilter(Filter<E> newFilter) {
//         if (newFilter != null) {
//             filterList.add(newFilter);
//         }
//     }

//     @Override
//     public final void doAppend(E eventObject) {
//         // Guard: if we are already inside doAppend on this thread, bail out.
//         if (Boolean.TRUE.equals(guard.get())) {
//             return;
//         }
//         // Mark entry.
//         guard.set(Boolean.TRUE);
//         try {
//             // -----------------------------------------------------------------
//             // 1) Appender must be started
//             // -----------------------------------------------------------------
//             if (!isStarted()) {
//                 handleNotStarted(eventObject);
//                 return;
//             }
//             // -----------------------------------------------------------------
//             // 2) Filter chain decision
//             // -----------------------------------------------------------------
//             FilterReply decision;
//             try {
//                 decision = getFilterChainDecision(eventObject);
//             } catch (Throwable t) {
//                 // filter chain threw – treat as an error
//                 handleException(t);
//                 return;
//             }
//             if (decision == FilterReply.DENY) {
//                 // Event is dropped – nothing else to do.
//                 return;
//             }
//             // -----------------------------------------------------------------
//             // 3) Actual appending
//             // -----------------------------------------------------------------
//             try {
//                 append(eventObject);
//             } catch (Throwable t) {
//                 handleException(t);
//             }
//         } finally {
//             // Always clear the guard, even when an exception propagates.
//             guard.set(Boolean.FALSE);
//         }
//     }
}