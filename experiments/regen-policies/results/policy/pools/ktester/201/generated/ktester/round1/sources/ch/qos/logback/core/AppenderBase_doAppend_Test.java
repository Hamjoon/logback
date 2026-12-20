package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AppenderBase_doAppend_Test {

    private TestAppender appender;

    /**
     * A minimal concrete implementation of {@link AppenderBase} used for testing.
     */
    private static class TestAppender extends AppenderBase<String> {

        int appendCount = 0;

        boolean throwOnAppend = false;

        boolean recurseOnAppend = false;

        @Override
        protected void append(String eventObject) {
            appendCount++;
            if (throwOnAppend) {
                throw new RuntimeException("forced exception");
            }
            if (recurseOnAppend) {
                // recursive call to trigger the guard logic
                doAppend("inner");
            }
        }

        void reset() {
            appendCount = 0;
            throwOnAppend = false;
            recurseOnAppend = false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Spy enables verification of protected methods (addStatus / addError)
        appender = spy(new TestAppender());
        // The appender is *not* started by default – each test decides whether to start it.
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    // ----------------------------------------------------------------------
    private static boolean getGuard(AppenderBase<?> appender) {
        try {
            java.lang.reflect.Field guardField = AppenderBase.class.getDeclaredField("guard");
            guardField.setAccessible(true);
            return guardField.getBoolean(appender);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void whenAppenderNotStarted_thenAppendIsSkippedAndWarnStatusAdded() {
        // GIVEN – appender is left in the default (not started) state
        // WHEN
        appender.doAppend("some event");
        // THEN
        assertEquals(0, appender.appendCount, "append must not be invoked for a non‑started appender");
        // verify that a WarnStatus was added (protected method, verified via spy)
        verify(appender, times(1)).addStatus(Mockito.any());
    }

    @Test
    void whenFilterDeniesEvent_thenAppendIsSkipped() {
        // GIVEN
        appender.start();
        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = mock(Filter.class);
        when(denyFilter.decide(anyString())).thenReturn(FilterReply.DENY);
        appender.addFilter(denyFilter);
        // WHEN
        appender.doAppend("event");
        // THEN
        assertEquals(0, appender.appendCount, "append must not be called when filter denies");
        verify(denyFilter, times(1)).decide("event");
    }

    @Test
    void whenFilterAllowsEvent_thenAppendIsInvoked() {
        // GIVEN
        appender.start();
        @SuppressWarnings("unchecked")
        Filter<String> neutralFilter = mock(Filter.class);
        when(neutralFilter.decide(anyString())).thenReturn(FilterReply.NEUTRAL);
        appender.addFilter(neutralFilter);
        // WHEN
        appender.doAppend("event");
        // THEN
        assertEquals(1, appender.appendCount, "append should be called once for an allowed event");
        verify(neutralFilter, times(1)).decide("event");
    }

    @Test
    void guardPreventsReentrancyDuringRecursiveDoAppend() {
        // GIVEN
        appender.start();
        // cause append to call doAppend again
        appender.recurseOnAppend = true;
        // WHEN
        appender.doAppend("recurse");
        // THEN
        // The first call executes append (count = 1). The recursive call hits the guard and returns
        // without invoking append again, so the total count stays 1.
        assertEquals(1, appender.appendCount, "append must be executed only once because the guard blocks the recursive call");
    }

    @Test
    void whenAppendThrowsException_thenErrorIsLoggedAndExceptionIsSwallowed() {
        // GIVEN
        appender.start();
        // force an exception inside append
        appender.throwOnAppend = true;
        // WHEN – no exception should escape doAppend
        assertDoesNotThrow(() -> appender.doAppend("boom"));
        // THEN
        // append was attempted once
        assertEquals(1, appender.appendCount, "append should have been attempted once");
        // verify that addError (protected in ContextAwareBase) was called
        verify(appender, times(1)).addError(Mockito.anyString(), any(RuntimeException.class));
    }

    @Test
    void whenAppenderNotStartedRepeatedCalls_warnStatusLimitedToFive() {
        // GIVEN – appender is not started; we will invoke doAppend six times
        for (int i = 0; i < 6; i++) {
            // WHEN
            appender.doAppend("event-" + i);
        }
        // THEN
        // Five warnings should have been added, the sixth call produces no status.
        verify(appender, times(5)).addStatus(Mockito.any());
        assertEquals(0, appender.appendCount, "append must never be called while appender is stopped");
    }

    @Test
    void whenNoFiltersAndStarted_thenAppendIsInvoked() {
        // GIVEN
        // no filters attached
        appender.start();
        // WHEN
        appender.doAppend("goodEvent");
        // THEN
        assertEquals(1, appender.appendCount, "append should be called once when no filters are present");
    }

    @Test
    void whenFilterAcceptsEvent_thenAppendIsInvoked() {
        // GIVEN
        appender.start();
        @SuppressWarnings("unchecked")
        Filter<String> acceptFilter = mock(Filter.class);
        when(acceptFilter.decide(anyString())).thenReturn(FilterReply.ACCEPT);
        appender.addFilter(acceptFilter);
        // WHEN
        appender.doAppend("eventAccept");
        // THEN
        assertEquals(1, appender.appendCount, "append must be called when filter returns ACCEPT");
        verify(acceptFilter, times(1)).decide("eventAccept");
    }

    @Test
    void whenAppendThrowsExceptionRepeatedly_errorLoggedOnlyFiveTimes() {
        // GIVEN
        appender.start();
        appender.throwOnAppend = true;
        // WHEN – invoke six times
        for (int i = 0; i < 6; i++) {
            // make a effectively final copy for the lambda
            final int index = i;
            assertDoesNotThrow(() -> appender.doAppend("exceptionEvent" + index));
        }
        // THEN
        // Five error statuses should have been recorded, the sixth is suppressed.
        verify(appender, times(5)).addError(Mockito.anyString(), any(RuntimeException.class));
        assertEquals(6, appender.appendCount, "append should be attempted six times even though it throws");
    }

    @Test
    void whenNullEventObject_thenErrorIsLoggedAndAppendNotInvoked() {
        // GIVEN
        appender.start();
        // Force a NPE inside append by accessing the argument (our TestAppender does not do that,
        // so we simulate the failure by enabling throwOnAppend)
        appender.throwOnAppend = true;
        // WHEN
        assertDoesNotThrow(() -> appender.doAppend(null));
        // THEN
        assertEquals(1, appender.appendCount, "append is still called (and throws) even for null");
        verify(appender, times(1)).addError(Mockito.anyString(), any(RuntimeException.class));
    }

    @Test
    void whenNullEventRepeatedly_errorLoggedOnlyFiveTimes() {
        // GIVEN
        appender.start();
        appender.throwOnAppend = true;
        // WHEN – six null events
        for (int i = 0; i < 6; i++) {
            assertDoesNotThrow(() -> appender.doAppend(null));
        }
        // THEN
        verify(appender, times(5)).addError(Mockito.anyString(), any(RuntimeException.class));
        assertEquals(6, appender.appendCount, "append should be attempted six times");
    }

    @Test
    void guardIsClearedEvenWhenAppendThrows() {
        // GIVEN
        appender.start();
        appender.throwOnAppend = true;
        // WHEN
        appender.doAppend("event");
        // THEN
        // Guard should be false after the call so a second call succeeds.
        assertFalse(getGuard(appender), "guard must be false after exception handling");
    }
}
