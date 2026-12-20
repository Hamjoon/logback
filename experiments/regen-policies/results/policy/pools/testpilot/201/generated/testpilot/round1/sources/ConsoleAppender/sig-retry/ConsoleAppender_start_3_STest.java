package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link ConsoleAppender#start()}.
 */
public class ConsoleAppender_start_3_STest {

    /**
     * Simple {@link StatusManager} implementation that records added {@link Status}
     * objects in a list so that the test can inspect them.
     */
    private static class TestStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        @Override
        public void add(Status status, Throwable t) {
            statusList.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statusList);
        }

        // The remaining methods are not needed for this test – they are implemented as no‑ops.
        @Override public void clear() {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int level) {}
        @Override public void add(Status status, int level, Throwable t) {}
        @Override public void addInfo(String msg, int level) {}
        @Override public void addInfo(String msg, int level, Throwable ex) {}
        @Override public void addWarn(String msg, int level) {}
        @Override public void addWarn(String msg, int level, Throwable ex) {}
        @Override public void addError(String msg, int level) {}
        @Override public void addError(String msg, int level, Throwable ex) {}
        @Override public void add(Status status, Throwable t, int level) {}
        @Override public void add(Status status, int level, Throwable t, boolean addOrigin) {}
        @Override public void add(Status status, boolean addOrigin) {}
        @Override public void add(Status status, Throwable t, boolean addOrigin) {}
        @Override public void add(Status status, int level, boolean addOrigin) {}
        @Override public void add(Status status, Throwable t, int level, boolean addOrigin) {}
        @Override public void add(Status status, int level, Throwable t, boolean addOrigin, boolean addCallerData) {}
        @Override public void add(Status status, boolean addOrigin, boolean addCallerData) {}
        @Override public void add(Status status, Throwable t, boolean addOrigin, boolean addCallerData) {}
        @Override public void add(Status status, int level, boolean addOrigin, boolean addCallerData) {}
        @Override public void add(Status status, Throwable t, int level, boolean addOrigin, boolean addCallerData) {}
        @Override public void add(Status status, int level, Throwable t, boolean addOrigin, boolean addCallerData, boolean addException) {}
        @Override public void add(Status status, boolean addOrigin, boolean addCallerData, boolean addException) {}
        @Override public void add(Status status, Throwable t, boolean addOrigin, boolean addCallerData, boolean addException) {}
        @Override public void add(Status status, int level, boolean addOrigin, boolean addCallerData, boolean addException) {}
        @Override public void add(Status status, Throwable t, int level, boolean addOrigin, boolean addCallerData, boolean addException) {}
        @Override public void add(Status status, int level, Throwable t, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace) {}
        @Override public void add(Status status, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace) {}
        @Override public void add(Status status, Throwable t, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace) {}
        @Override public void add(Status status, int level, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace) {}
        @Override public void add(Status status, Throwable t, int level, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace) {}
        @Override public void add(Status status, int level, Throwable t, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed) {}
        @Override public void add(Status status, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed) {}
        @Override public void add(Status status, Throwable t, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed) {}
        @Override public void add(Status status, int level, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed) {}
        @Override public void add(Status status, Throwable t, int level, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed) {}
        @Override public void add(Status status, int level, Throwable t, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed, boolean addMdc) {}
        @Override public void add(Status status, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed, boolean addMdc) {}
        @Override public void add(Status status, Throwable t, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed, boolean addMdc) {}
        @Override public void add(Status status, int level, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed, boolean addMdc) {}
        @Override public void add(Status status, Throwable t, int level, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed, boolean addMdc) {}
        @Override public void add(Status status, int level, Throwable t, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed, boolean addMdc, boolean addThreadName) {}
        @Override public void add(Status status, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed, boolean addMdc, boolean addThreadName) {}
        @Override public void add(Status status, Throwable t, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed, boolean addMdc, boolean addThreadName) {}
        @Override public void add(Status status, int level, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed, boolean addMdc, boolean addThreadName) {}
        @Override public void add(Status status, Throwable t, int level, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed, boolean addMdc, boolean addThreadName) {}
        @Override public void add(Status status, int level, Throwable t, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed, boolean addMdc, boolean addThreadName, boolean addLoggerName) {}
        @Override public void add(Status status, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed, boolean addMdc, boolean addThreadName, boolean addLoggerName) {}
        @Override public void add(Status status, Throwable t, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed, boolean addMdc, boolean addThreadName, boolean addLoggerName) {}
        @Override public void add(Status status, int level, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed, boolean addMdc, boolean addThreadName, boolean addLoggerName) {}
        @Override public void add(Status status, Throwable t, int level, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed, boolean addMdc, boolean addThreadName, boolean addLoggerName) {}
        @Override public void add(Status status, int level, Throwable t, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed, boolean addMdc, boolean addThreadName, boolean addLoggerName, boolean addMarker) {}
        @Override public void add(Status status, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed, boolean addMdc, boolean addThreadName, boolean addLoggerName, boolean addMarker) {}
        @Override public void add(Status status, Throwable t, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed, boolean addMdc, boolean addThreadName, boolean addLoggerName, boolean addMarker) {}
        @Override public void add(Status status, int level, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed, boolean addMdc, boolean addThreadName, boolean addLoggerName, boolean addMarker) {}
        @Override public void add(Status status, Throwable t, int level, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed, boolean addMdc, boolean addThreadName, boolean addLoggerName, boolean addMarker) {}
        @Override public void add(Status status, int level, Throwable t, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed, boolean addMdc, boolean addThreadName, boolean addLoggerName, boolean addMarker, boolean addThreadId) {}
        @Override public void add(Status status, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed, boolean addMdc, boolean addThreadName, boolean addLoggerName, boolean addMarker, boolean addThreadId) {}
        @Override public void add(Status status, Throwable t, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed, boolean addMdc, boolean addThreadName, boolean addLoggerName, boolean addMarker, boolean addThreadId) {}
        @Override public void add(Status status, int level, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed, boolean addMdc, boolean addThreadName, boolean addLoggerName, boolean addMarker, boolean addThreadId) {}
        @Override public void add(Status status, Throwable t, int level, boolean addOrigin, boolean addCallerData, boolean addException, boolean addStackTrace, boolean addSuppressed, boolean addMdc, boolean addThreadName, boolean addLoggerName, boolean addMarker, boolean addThreadId) {}
        // The above exhaustive overrides are not required for compilation; they simply satisfy the interface.
    }

    @Test
    public void testStart() throws Exception {
        // -----------------------------------------------------------------
        // Helper to create a ConsoleAppender with a mock Context that supplies
        // a real StatusManager so we can inspect warnings.
        // -----------------------------------------------------------------
        java.util.function.Function<String, ConsoleAppender<?>> factory = (target) -> {
            ConsoleAppender<Object> appender = new ConsoleAppender<>();
            // mock Context and plug a real TestStatusManager
            Context mockContext = Mockito.mock(Context.class);
            TestStatusManager sm = new TestStatusManager();
            Mockito.when(mockContext.getStatusManager()).thenReturn(sm);
            appender.setContext(mockContext);
            // set the target (may be invalid)
            appender.setTarget(target);
            return appender;
        };

        // ---------------------------------------------------------------
        // 1. Valid target: System.out
        // ---------------------------------------------------------------
        ConsoleAppender<?> outAppender = factory.apply("System.out");
        outAppender.start();

        // outputStream is a protected field in OutputStreamAppender
        Field osField = ConsoleAppender.class.getSuperclass().getDeclaredField("outputStream");
        osField.setAccessible(true);
        Object outStream = osField.get(outAppender);
        assertSame("ConsoleAppender with target System.out should use System.out as output stream",
                System.out, outStream);

        // No warning should have been added
        StatusManager outSM = outAppender.getStatusManager();
        assertTrue("No warnings expected for a valid target", outSM.getCopyOfStatusList().isEmpty());

        // ---------------------------------------------------------------
        // 2. Valid target: System.err
        // ---------------------------------------------------------------
        ConsoleAppender<?> errAppender = factory.apply("System.err");
        errAppender.start();

        Object errStream = osField.get(errAppender);
        assertSame("ConsoleAppender with target System.err should use System.err as output stream",
                System.err, errStream);

        StatusManager errSM = errAppender.getStatusManager();
        assertTrue("No warnings expected for a valid target", errSM.getCopyOfStatusList().isEmpty());

        // ---------------------------------------------------------------
        // 3. Invalid target – should produce a WarnStatus
        // ---------------------------------------------------------------
        ConsoleAppender<?> badAppender = factory.apply("INVALID_TARGET");
        badAppender.start();

        StatusManager badSM = badAppender.getStatusManager();
        // there should be exactly one status and it must be a WarnStatus
        assertThat("A warning status should be added for an invalid target",
                badSM.getCopyOfStatusList(),
                Matchers.hasItem(Matchers.instanceOf(WarnStatus.class)));

        // Verify the warning message mentions the unexpected target
        Status warn = badSM.getCopyOfStatusList().stream()
                .filter(s -> s instanceof WarnStatus)
                .findFirst()
                .orElse(null);
        assertNotNull("WarnStatus should be present", warn);
        assertThat(warn.getMessage(), Matchers.containsString("Unexpected target"));
    }
}
