package ch.qos.logback.core;

import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class AppenderBase_doAppend_Test {

    private TestAppender appender;

    /**
     * Simple concrete implementation of AppenderBase that records calls and
     * allows us to inject failures or capture status/error messages.
     */
    private static class TestAppender extends AppenderBase<String> {

        boolean appendInvoked = false;

        RuntimeException appendException = null;

        final List<Status> capturedStatuses = new ArrayList<>();

        final List<String> capturedErrors = new ArrayList<>();

        @Override
        protected void append(String eventObject) {
            appendInvoked = true;
            if (appendException != null) {
                throw appendException;
            }
        }

        // The base class declares these methods as public, so we must keep the
        // visibility at least public when overriding.
        @Override
        public void addStatus(Status status) {
            capturedStatuses.add(status);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            capturedErrors.add(msg);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
        appender.setName("TEST");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects
        if (appender.isStarted()) {
            appender.stop();
        }
        // Reset the private guard flag in case a test left it true
        try {
            Field guardField = AppenderBase.class.getDeclaredField("guard");
            guardField.setAccessible(true);
            guardField.setBoolean(appender, false);
        } catch (Exception ignored) {
        }
    }

    @Test
    void testDoAppendWhenNotStartedAddsWarnStatusAndReturns() {
        // Guard: appender is NOT started
        assertFalse(appender.isStarted());
        appender.doAppend("event");
        // A WarnStatus should have been recorded
        assertFalse(appender.capturedStatuses.isEmpty(), "Expected a warning status");
        Status status = appender.capturedStatuses.get(0);
        assertTrue(status instanceof WarnStatus, "Status should be a WarnStatus");
        assertTrue(status.getMessage().contains("Attempted to append to non started appender"), "Warning message should mention non‑started appender");
        // Append should not have been invoked
        assertFalse(appender.appendInvoked, "append() must not be called when not started");
    }

    @Test
    void testDoAppendWhenFilterDeniesDoesNotInvokeAppend() {
        // Start the appender so that the started‑check passes
        appender.start();
        assertTrue(appender.isStarted());
        // Mock a filter that denies the event
        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = mock(Filter.class);
        when(denyFilter.decide(any())).thenReturn(FilterReply.DENY);
        appender.addFilter(denyFilter);
        appender.doAppend("event");
        // Append must not be called because the filter denied the event
        assertFalse(appender.appendInvoked, "append() must not be called when filter denies");
        // No error or warning should be recorded
        assertTrue(appender.capturedErrors.isEmpty(), "No errors should be recorded");
        assertTrue(appender.capturedStatuses.isEmpty(), "No statuses should be recorded");
    }

    @Test
    void testDoAppendWhenStartedAndFilterAcceptsCallsAppend() {
        // Start the appender
        appender.start();
        assertTrue(appender.isStarted());
        // Mock a filter that accepts (NEUTRAL) the event
        @SuppressWarnings("unchecked")
        Filter<String> acceptFilter = mock(Filter.class);
        when(acceptFilter.decide(any())).thenReturn(FilterReply.NEUTRAL);
        appender.addFilter(acceptFilter);
        appender.doAppend("event");
        // Append should have been invoked exactly once
        assertTrue(appender.appendInvoked, "append() should be called for accepted event");
        // No errors or warnings should be recorded
        assertTrue(appender.capturedErrors.isEmpty(), "No errors should be recorded");
        assertTrue(appender.capturedStatuses.isEmpty(), "No statuses should be recorded");
    }

    @Test
    void testDoAppendWhenAppendThrowsAddsError() {
        // Start the appender
        appender.start();
        assertTrue(appender.isStarted());
        // Configure the concrete appender to throw an exception on append
        appender.appendException = new RuntimeException("boom");
        appender.doAppend("event");
        // Append was attempted (and threw)
        assertTrue(appender.appendInvoked, "append() should have been attempted");
        // An error should have been recorded
        assertFalse(appender.capturedErrors.isEmpty(), "An error should be recorded");
        String errorMsg = appender.capturedErrors.get(0);
        assertTrue(errorMsg.contains("Appender [TEST] failed to append."), "Error message should contain appender name");
    }

    @Test
    void testGuardReentrancyPreventsReEntry() throws Exception {
        // Simulate that another thread is already inside doAppend by setting guard = true
        Field guardField = AppenderBase.class.getDeclaredField("guard");
        guardField.setAccessible(true);
        guardField.setBoolean(appender, true);
        // Even if the appender is started, the guard should cause an early return
        appender.start();
        assertTrue(appender.isStarted());
        appender.doAppend("event1");
        // Append must not be called because guard prevented entry
        assertFalse(appender.appendInvoked, "append() must not be called when guard is true");
        // Guard should remain true (the method returned before resetting it)
        assertTrue(guardField.getBoolean(appender), "guard flag should stay true after early return");
        // No error or status should be recorded
        assertTrue(appender.capturedErrors.isEmpty(), "No errors should be recorded");
        assertTrue(appender.capturedStatuses.isEmpty(), "No statuses should be recorded");
    }

    @Test
    void testDoAppendWhenFilterDecisionThrowsAddsError() throws Exception {
        // Start the appender
        appender.start();
        assertTrue(appender.isStarted());
        // Mock a filter that throws an exception during decide()
        @SuppressWarnings("unchecked")
        Filter<String> explodingFilter = mock(Filter.class);
        when(explodingFilter.decide(any())).thenThrow(new RuntimeException("filter exploded"));
        appender.addFilter(explodingFilter);
        appender.doAppend("testEvent");
        // Append must not be called because the exception occurs before it
        assertFalse(appender.appendInvoked, "append() should not be called when filter throws");
        // An error should have been recorded by doAppend's catch block
        assertFalse(appender.capturedErrors.isEmpty(), "An error should be recorded for filter exception");
        // Guard must be reset to false after the exception handling
        Field guardField = AppenderBase.class.getDeclaredField("guard");
        guardField.setAccessible(true);
        assertFalse(guardField.getBoolean(appender), "guard flag should be false after handling exception");
    }

    @Test
    void testDoAppendWithNullEventObjectDoesNotThrow() {
        // Start the appender; no filters are added
        appender.start();
        assertTrue(appender.isStarted());
        // Passing null should not cause the method to throw; append will receive null
        assertDoesNotThrow(() -> appender.doAppend(null), "doAppend should handle null eventObject gracefully");
        // Since there are no filters, append should be invoked with null
        assertTrue(appender.appendInvoked, "append() should be called even when eventObject is null");
        // No errors or warnings should be recorded
        assertTrue(appender.capturedErrors.isEmpty(), "No errors should be recorded for null event");
        assertTrue(appender.capturedStatuses.isEmpty(), "No statuses should be recorded for null event");
    }
}
