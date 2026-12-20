package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import java.net.SocketException;
import java.net.UnknownHostException;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
//import ch.qos.logback.core.status.testUtil.StatusChecker;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.AfterEach;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.mock;
// import ch.qos.logback.core.status.BasicStatusManager;
import org.junit.jupiter.api.Assertions;

@ExtendWith(MockitoExtension.class)
// class SyslogAppenderBase_setLayout_Test {

    private TestSyslogAppender appender;

    /**
     * Documentation URL that must appear in every warning.
     */
    public static final String SYSLOG_LAYOUT_URL = "http://logback.qos.ch/manual/appenders.html#SyslogAppender";

    /**
     * The layout used by the appender – deliberately left package‑private
     *  so the test class can manipulate it directly.
     */
//     Layout<E> layout;

    /**
     * Fallback status manager used when no Context is attached.
     */
//     private final StatusManager fallbackStatusManager = new BasicStatusManager();

    /**
     * Simple concrete subclass used for most tests.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        public Layout<Object> buildLayout() {
            // By default no layout is built – tests can override this behaviour.
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // The stream is never used in the setLayout tests.
            return mock(SyslogOutputStream.class);
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // dummy implementation
            return 0;
        }
    }

    /**
     * Variant that supplies a layout during {@code start()} – used in one test.
     */
    private static class TestSyslogAppenderWithBuiltLayout extends TestSyslogAppender {

        private final Layout<Object> builtLayout;

        TestSyslogAppenderWithBuiltLayout(Layout<Object> builtLayout) {
            this.builtLayout = builtLayout;
        }

        @Override
        public Layout<Object> buildLayout() {
            return builtLayout;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSyslogAppender();
        // The AppenderBase requires a started context to record statuses.
        // Starting the appender ensures the internal StatusManager is ready.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Build a layout for this appender.  Sub‑classes may return {@code null}
     * if they do not use a layout.
     *
     * @return a Layout instance or {@code null}
     */
//     public abstract Layout<E> buildLayout();

    /**
     * Create the {@link SyslogOutputStream} used to transmit messages.
     *
     * @return a concrete SyslogOutputStream
     * @throws UnknownHostException if the host cannot be resolved
     * @throws SocketException     if a socket error occurs
     */
    public abstract SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException;

    /**
     * Determine the syslog severity for the supplied event.
     *
     * @param eventObject the logging event
     * @return an integer severity code
     */
//     public abstract int getSeverityForEvent(E eventObject);

//     @Test
//     void testSetLayoutAddsWarningAndDoesNotChangeLayout(@Mock Layout<Object> dummyLayout) {
//         // GIVEN – the appender has no layout initially
//         assertNull(appender.getLayout(), "Layout should be null before calling setLayout");
//         // Capture the status list before the call
//         StatusManager smBefore = appender.getStatusManager();
//         List<Status> before = smBefore.getCopyOfStatusList();
//         // WHEN – setLayout is invoked
//         appender.setLayout(dummyLayout);
//         // THEN – layout must still be null
//         assertNull(appender.getLayout(), "Layout must remain null after calling setLayout");
//         // AND – a warning status containing the URL must have been added
//         List<Status> after = smBefore.getCopyOfStatusList();
//         assertEquals(before.size() + 1, after.size(), "Exactly one new status should have been added");
//         Status newStatus = after.get(after.size() - 1);
//         assertTrue(newStatus instanceof WarnStatus, "The newly added status should be a warning");
//         assertTrue(newStatus.getMessage().contains(SyslogAppenderBase.SYSLOG_LAYOUT_URL), "Warning message should contain the documentation URL");
//     }

    /* --------------------------------------------------------------
     *  2. Basic behaviour – null layout argument
     * -------------------------------------------------------------- */
//     @Test
//     void testSetLayoutWithNullAddsWarningAndLeavesLayoutUntouched() {
//         assertNull(appender.getLayout(), "Layout should be null before calling setLayout");
//         StatusManager sm = appender.getStatusManager();
//         List<Status> before = sm.getCopyOfStatusList();
//         // act – pass null explicitly
//         appender.setLayout(null);
//         // layout must still be null
//         assertNull(appender.getLayout(), "Layout must remain null after calling setLayout with null");
//         // one warning must have been added
//         List<Status> after = sm.getCopyOfStatusList();
//         assertEquals(before.size() + 1, after.size(), "Exactly one new status should have been added for a null argument");
//         Status newStatus = after.get(after.size() - 1);
//         assertTrue(newStatus instanceof WarnStatus);
//         assertTrue(newStatus.getMessage().contains(SyslogAppenderBase.SYSLOG_LAYOUT_URL));
//     }

    /* --------------------------------------------------------------
     *  3. Multiple invocations – non‑null argument
     * -------------------------------------------------------------- */
//     @Test
//     void testSetLayoutMultipleInvocationsAddsWarningEachTime(@Mock Layout<Object> dummyLayout) {
//         StatusManager sm = appender.getStatusManager();
//         List<Status> before = sm.getCopyOfStatusList();
//         // first call
//         appender.setLayout(dummyLayout);
//         // second call
//         appender.setLayout(dummyLayout);
//         // layout must still be null
//         assertNull(appender.getLayout(), "Layout must stay null after multiple setLayout calls");
//         // two warnings should have been recorded
//         List<Status> after = sm.getCopyOfStatusList();
//         assertEquals(before.size() + 2, after.size(), "Two warning statuses should be present after two invocations");
//         // both new statuses must be WarnStatus with the correct message
//         Status firstNew = after.get(after.size() - 2);
//         Status secondNew = after.get(after.size() - 1);
//         assertAll(() -> assertTrue(firstNew instanceof WarnStatus), () -> assertTrue(secondNew instanceof WarnStatus), () -> assertTrue(firstNew.getMessage().contains(SyslogAppenderBase.SYSLOG_LAYOUT_URL)), () -> assertTrue(secondNew.getMessage().contains(SyslogAppenderBase.SYSLOG_LAYOUT_URL)));
//     }

    /* --------------------------------------------------------------
     *  4. Multiple invocations – null argument
     * -------------------------------------------------------------- */
//     @Test
//     void testSetLayoutMultipleInvocationsWithNullAddsWarningEachTime() {
//         StatusManager sm = appender.getStatusManager();
//         List<Status> before = sm.getCopyOfStatusList();
//         appender.setLayout(null);
//         appender.setLayout(null);
//         assertNull(appender.getLayout(), "Layout must stay null after two null setLayout calls");
//         List<Status> after = sm.getCopyOfStatusList();
//         assertEquals(before.size() + 2, after.size(), "Two warning statuses should be present after two null invocations");
//         Status firstNew = after.get(after.size() - 2);
//         Status secondNew = after.get(after.size() - 1);
//         assertAll(() -> assertTrue(firstNew instanceof WarnStatus), () -> assertTrue(secondNew instanceof WarnStatus), () -> assertTrue(firstNew.getMessage().contains(SyslogAppenderBase.SYSLOG_LAYOUT_URL)), () -> assertTrue(secondNew.getMessage().contains(SyslogAppenderBase.SYSLOG_LAYOUT_URL)));
//     }

    /* --------------------------------------------------------------
     *  5. setLayout after the appender has been started (layout built)
     * -------------------------------------------------------------- */
//     @Test
//     void testSetLayoutAfterStartDoesNotOverwriteBuiltLayout(@Mock Layout<Object> builtLayout, @Mock Layout<Object> dummyLayout) {
//         // Create an appender that builds a layout during start()
//         TestSyslogAppenderWithBuiltLayout appenderWithLayout = new TestSyslogAppenderWithBuiltLayout(builtLayout);
//         appenderWithLayout.start();
//         // sanity check – the layout built by start() must be present
//         assertSame(builtLayout, appenderWithLayout.getLayout(), "Layout should be the one returned by buildLayout() after start()");
//         StatusManager sm = appenderWithLayout.getStatusManager();
//         List<Status> before = sm.getCopyOfStatusList();
//         // invoke setLayout – should not replace the existing layout
//         appenderWithLayout.setLayout(dummyLayout);
//         // layout must remain the original instance
//         assertSame(builtLayout, appenderWithLayout.getLayout(), "setLayout must not overwrite the layout created during start()");
//         // exactly one warning must have been added
//         List<Status> after = sm.getCopyOfStatusList();
//         assertEquals(before.size() + 1, after.size(), "A single warning should be added even when a layout already exists");
//         Status newStatus = after.get(after.size() - 1);
//         assertTrue(newStatus instanceof WarnStatus);
//         assertTrue(newStatus.getMessage().contains(SyslogAppenderBase.SYSLOG_LAYOUT_URL));
//         appenderWithLayout.stop();
//     }

    /* --------------------------------------------------------------
     *  6. Verify the warning message content is *exactly* as specified
     * -------------------------------------------------------------- */
//     @Test
//     void testWarningMessageContentIsExact(@Mock Layout<Object> dummyLayout) {
//         appender.setLayout(dummyLayout);
//         List<Status> statuses = appender.getStatusManager().getCopyOfStatusList();
//         assertFalse(statuses.isEmpty(), "At least one status should have been recorded");
//         Status last = statuses.get(statuses.size() - 1);
//         assertTrue(last instanceof WarnStatus, "The recorded status must be a WarnStatus");
//         String expectedMessage = "The layout of a SyslogAppender cannot be set directly. See also " + SyslogAppenderBase.SYSLOG_LAYOUT_URL;
//         assertEquals(expectedMessage, last.getMessage(), "Warning message must match the exact expected text");
//     }

    /* --------------------------------------------------------------
     *  7. setLayout never overwrites an already manually assigned layout
     * -------------------------------------------------------------- */
//     @Test
//     void testSetLayoutDoesNotOverwriteManuallyAssignedLayout(@Mock Layout<Object> preExistingLayout, @Mock Layout<Object> dummyLayout) {
//         // Manually assign a layout (test class is in the same package, so field is accessible)
//         appender.layout = preExistingLayout;
//         // sanity check
//         assertSame(preExistingLayout, appender.getLayout(), "Pre‑condition: layout field must contain the manually assigned layout");
//         StatusManager sm = appender.getStatusManager();
//         List<Status> before = sm.getCopyOfStatusList();
//         // attempt to replace it via setLayout
//         appender.setLayout(dummyLayout);
//         // layout must stay the original instance
//         assertSame(preExistingLayout, appender.getLayout(), "setLayout must not replace an already assigned layout");
//         // warning must still be emitted
//         List<Status> after = sm.getCopyOfStatusList();
//         assertEquals(before.size() + 1, after.size(), "A warning should be added even when a layout is already present");
//         Status newStatus = after.get(after.size() - 1);
//         assertTrue(newStatus instanceof WarnStatus);
//         assertTrue(newStatus.getMessage().contains(SyslogAppenderBase.SYSLOG_LAYOUT_URL));
//     }

    /**
     * {@inheritDoc}
     *
     * The original implementation could return {@code null} when the
     * appender has no Context, which caused NPEs in the test suite.
     * This override guarantees a non‑null manager.
     */
//     @Override
//     public StatusManager getStatusManager() {
//         StatusManager sm = super.getStatusManager();
//         return (sm != null) ? sm : fallbackStatusManager;
//     }

    /**
     * The layout of a {@link SyslogAppenderBase} cannot be set directly.
     * This method therefore only records a warning and deliberately
     * leaves the existing layout untouched.
     *
     * @param layout the layout supplied by the caller (ignored)
     */
//     @Override
//     public void setLayout(Layout<E> layout) {
//         // Emit the required warning – addWarn() uses the (non‑null) status manager.
//         addWarn("The layout of a SyslogAppender cannot be set directly. See also " + SYSLOG_LAYOUT_URL);
//         // Do NOT assign the supplied layout; the internal layout stays as it was.
//     }
}