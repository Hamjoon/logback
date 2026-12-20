package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.status.Status;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class AppenderBase_doAppend_Test {

    /**
     * Simple concrete implementation of {@link AppenderBase} used only for testing.
     * It records calls to {@code append}, and can be configured to throw from
     * {@code append}, {@code addError} or {@code addStatus}.
     */
    private static class TestAppender extends AppenderBase<String> {

        int appendInvocationCount = 0;

        /**
         * flag used by the original tests – set to true on first append call
         */
        public boolean appendCalled = false;

        // exception from append()
        RuntimeException toThrow = null;

        // exception from addError()
        RuntimeException errorThrow = null;

        // exception from addStatus()
        RuntimeException statusThrow = null;

        final List<String> recordedStatusMessages = new ArrayList<>();

        final List<Throwable> recordedErrors = new ArrayList<>();

        @Override
        protected void append(String eventObject) {
            appendInvocationCount++;
            appendCalled = true;
            if (toThrow != null) {
                throw toThrow;
            }
        }

        @Override
        public void addError(String msg, Throwable ex) {
            if (errorThrow != null) {
                throw errorThrow;
            }
            recordedErrors.add(ex);
            recordedStatusMessages.add(msg);
        }

        @Override
        public void addStatus(Status status) {
            if (statusThrow != null) {
                throw statusThrow;
            }
            recordedStatusMessages.add(status.getMessage());
        }
    }

    /**
     * Appender whose {@code append} method recursively calls {@code doAppend}
     * to test the guard flag.
     */
    private static class ReentrantAppender extends TestAppender {

        @Override
        protected void append(String eventObject) {
            appendInvocationCount++;
            // recursive call – should be ignored because guard == true
            doAppend("innerEvent");
        }
    }

    /**
     * Uses reflection to read the private {@code guard} field of {@link AppenderBase}.
     */
    private static boolean isGuardSet(AppenderBase<?> appender) {
        try {
            Field guardField = AppenderBase.class.getDeclaredField("guard");
            guardField.setAccessible(true);
            return (boolean) guardField.get(appender);
        } catch (Exception e) {
            fail("Unable to access guard field via reflection", e);
            // unreachable
            return false;
        }
    }

    @Test
    void doAppendWhenAppenderNotStartedShouldNotInvokeAppend() {
        // given
        TestAppender appender = new TestAppender();
        appender.setName("testAppender");
        // appender.start() is NOT called → not started
        // when
        appender.doAppend("some event");
        // then
        assertFalse(appender.appendCalled, "append should not be called when appender is not started");
    }

    @Test
    void doAppendWhenFilterDeniesShouldSkipAppend() {
        // given
        TestAppender appender = new TestAppender();
        appender.setName("testAppender");
        appender.start();
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = mock(Filter.class);
        when(mockFilter.decide(anyString())).thenReturn(FilterReply.DENY);
        appender.addFilter(mockFilter);
        // when
        appender.doAppend("event to deny");
        // then
        assertFalse(appender.appendCalled, "append must not be called when filter denies");
        verify(mockFilter, times(1)).decide("event to deny");
    }

    @Test
    void doAppendWhenFilterAllowsShouldInvokeAppend() {
        // given
        TestAppender appender = new TestAppender();
        appender.setName("testAppender");
        appender.start();
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = mock(Filter.class);
        when(mockFilter.decide(anyString())).thenReturn(FilterReply.NEUTRAL);
        appender.addFilter(mockFilter);
        // when
        appender.doAppend("allowed event");
        // then
        assertTrue(appender.appendCalled, "append should be called when filter does not deny");
        verify(mockFilter, times(1)).decide("allowed event");
    }

    @Test
    void doAppendWhenAppendThrowsExceptionShouldBeHandledGracefully() {
        TestAppender appender = new TestAppender();
        appender.setName("testAppender");
        appender.start();
        appender.toThrow = new RuntimeException("simulated failure");
        assertDoesNotThrow(() -> appender.doAppend("event causing exception"), "doAppend must swallow exceptions thrown by the concrete append method");
        assertEquals(1, appender.appendInvocationCount, "append should have been invoked before the exception");
        assertEquals(1, appender.recordedErrors.size(), "addError should have been called once");
    }

    @Test
    void guardReEntrancy_PreventsRecursiveDoAppend() {
        // given
        ReentrantAppender appender = new ReentrantAppender();
        appender.setName("reentrant");
        appender.start();
        // when
        appender.doAppend("firstEvent");
        // then
        assertEquals(1, appender.appendInvocationCount, "append should be executed exactly once despite recursive call");
        // guard must be cleared after outer call finishes
        assertFalse(isGuardSet(appender), "guard flag must be false after processing");
    }

    @Test
    void appenderNotStarted_StatusRepeatLimit_FirstFiveCallsEmitWarn() throws Exception {
        TestAppender appender = new TestAppender();
        appender.setName("notStarted");
        // first five calls – each should add a WarnStatus
        for (int i = 0; i < 5; i++) {
            appender.doAppend("event" + i);
        }
        assertEquals(5, appender.recordedStatusMessages.size(), "Five WarnStatus messages should have been recorded");
        // sixth call – no further status
        appender.doAppend("event6");
        assertEquals(5, appender.recordedStatusMessages.size(), "No additional WarnStatus after ALLOWED_REPEATS is reached");
    }

    @Test
    void appendThrowsException_ErrorRepeatLimit_FirstFiveCallsReportError() {
        TestAppender appender = new TestAppender();
        appender.setName("errorAppender");
        appender.start();
        appender.toThrow = new RuntimeException("failure");
        // invoke six times
        for (int i = 0; i < 6; i++) {
            appender.doAppend("badEvent" + i);
        }
        // only first five should have recorded an error
        assertEquals(5, appender.recordedErrors.size(), "addError should be invoked only ALLOWED_REPEATS times");
    }

    @Test
    void filterChain_NoFilters_AppendsSuccessfully() {
        TestAppender appender = new TestAppender();
        appender.setName("noFilter");
        // no filters attached
        appender.start();
        appender.doAppend("eventNoFilter");
        assertEquals(1, appender.appendInvocationCount, "append should be invoked when no filters are attached");
    }

    @Test
    void filterChain_NeutralThenAccept_AllowsAppend() {
        TestAppender appender = new TestAppender();
        appender.setName("neutralAccept");
        appender.start();
        @SuppressWarnings("unchecked")
        Filter<String> first = mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> second = mock(Filter.class);
        when(first.decide(anyString())).thenReturn(FilterReply.NEUTRAL);
        when(second.decide(anyString())).thenReturn(FilterReply.ACCEPT);
        appender.addFilter(first);
        appender.addFilter(second);
        appender.doAppend("eventNeutralAccept");
        assertEquals(1, appender.appendInvocationCount, "append should be called when chain ends with ACCEPT");
        verify(first, times(1)).decide("eventNeutralAccept");
        verify(second, times(1)).decide("eventNeutralAccept");
    }

    @Test
    void guardClearedAfterException_SubsequentCallSucceeds() throws Exception {
        TestAppender appender = new TestAppender();
        appender.setName("guardAfterException");
        appender.start();
        appender.toThrow = new RuntimeException("first failure");
        // first call – exception swallowed
        appender.doAppend("eventCausingException");
        assertEquals(1, appender.appendInvocationCount);
        assertFalse(isGuardSet(appender), "guard must be cleared after exception");
        // reset throwable so second call succeeds
        appender.toThrow = null;
        appender.doAppend("secondEvent");
        assertEquals(2, appender.appendInvocationCount, "append should be invoked again after guard reset");
    }

    @Test
    void nullEvent_IsForwardedToAppendWhenStarted() {
        TestAppender appender = new TestAppender();
        appender.setName("nullEvent");
        appender.start();
        // no filter, null should be passed straight to append
        appender.doAppend(null);
        assertEquals(1, appender.appendInvocationCount, "append should be called once with a null event");
    }

    @Test
    void filterChain_DenyShortCircuits_SubsequentFiltersNotInvoked() {
        TestAppender appender = new TestAppender();
        appender.setName("shortCircuit");
        appender.start();
        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> acceptFilter = mock(Filter.class);
        when(denyFilter.decide(anyString())).thenReturn(FilterReply.DENY);
        when(acceptFilter.decide(anyString())).thenReturn(FilterReply.ACCEPT);
        appender.addFilter(denyFilter);
        appender.addFilter(acceptFilter);
        appender.doAppend("eventDenyAfterAccept");
        assertEquals(0, appender.appendInvocationCount, "append must not be called when first filter denies");
        verify(denyFilter, times(1)).decide("eventDenyAfterAccept");
        verify(acceptFilter, never()).decide(anyString());
    }

    @Test
    void exceptionInFilterChain_IsHandledAndErrorRecorded() {
        TestAppender appender = new TestAppender();
        appender.setName("filterException");
        appender.start();
        @SuppressWarnings("unchecked")
        Filter<String> badFilter = mock(Filter.class);
        when(badFilter.decide(anyString())).thenThrow(new RuntimeException("filter failure"));
        appender.addFilter(badFilter);
        // doAppend must swallow the exception and invoke addError()
        appender.doAppend("eventTriggeringFilterException");
        assertEquals(0, appender.appendInvocationCount, "append must not be called when filter evaluation throws");
        assertEquals(1, appender.recordedErrors.size(), "addError should be called once for the filter exception");
    }

    @Test
    void exceptionInAddError_PropagatesToCaller() {
        TestAppender appender = new TestAppender();
        appender.setName("addErrorException");
        appender.start();
        appender.toThrow = new RuntimeException("append failure");
        appender.errorThrow = new RuntimeException("addError failure");
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> appender.doAppend("eventCausingAppendException"), "Exception from addError should propagate");
        assertEquals("addError failure", thrown.getMessage());
        // guard must be cleared even though exception propagates
        assertFalse(isGuardSet(appender), "guard flag must be cleared even when addError throws");
    }

    @Test
    void exceptionInAddStatus_WhenAppenderNotStarted_Propagates() {
        TestAppender appender = new TestAppender();
        appender.setName("addStatusException");
        // appender is NOT started
        appender.statusThrow = new RuntimeException("addStatus failure");
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> appender.doAppend("eventWhenNotStarted"), "Exception from addStatus should propagate");
        assertEquals("addStatus failure", thrown.getMessage());
        assertFalse(isGuardSet(appender), "guard flag must be cleared even when addStatus throws");
    }

    @Test
    void nullEvent_WithFilterThrowingException_HandledGracefully() {
        TestAppender appender = new TestAppender();
        appender.setName("nullEventFilterException");
        appender.start();
        @SuppressWarnings("unchecked")
        Filter<String> badFilter = mock(Filter.class);
        when(badFilter.decide(isNull())).thenThrow(new RuntimeException("filter NPE"));
        appender.addFilter(badFilter);
        // doAppend must not let the exception escape
        appender.doAppend(null);
        assertEquals(0, appender.appendInvocationCount, "append must not be called when filter throws");
        assertEquals(1, appender.recordedErrors.size(), "addError should be called for the filter exception");
    }
}
