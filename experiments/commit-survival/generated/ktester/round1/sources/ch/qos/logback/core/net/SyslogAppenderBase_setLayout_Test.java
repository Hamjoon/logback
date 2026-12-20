import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_setLayout_Test {

    private TestSyslogAppender appender;

    private Context context;

    /**
     * Concrete implementation used only for testing the abstract base class.
     */
//     private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        /**
         * Minimal {@link SyslogOutputStream} implementation that satisfies the
         * expectations of {@link SyslogAppenderBase#start()}.
         */
//         private static class DummySyslogOutputStream extends SyslogOutputStream {

//             @Override
//             public int getSendBufferSize() {
//                 // Return a harmless default value.
//                 return 0;
//             }

//             @Override
//             public void setSendBufferSize(int size) {
//                 // No‑op for the dummy implementation.
//             }

//             @Override
//             public void write(int b) throws IOException {
//                 // No actual I/O required for the test.
//             }

//             @Override
//             public void write(byte[] b, int off, int len) throws IOException {
//                 // No actual I/O required for the test.
//             }

//             @Override
//             public void close() throws IOException {
//                 // No resources to release.
//             }
        }

//         @Override
//         public Layout<Object> buildLayout() {
//             return null;
//         }

//         @Override
//         public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
//             // Return a dummy stream so that start() does not encounter a NPE.
//             return new DummySyslogOutputStream();
//         }

//         @Override
//         public int getSeverityForEvent(Object eventObject) {
//             return 0;
//         }
    }

    /**
     * Minimal {@link SyslogOutputStream} implementation that satisfies the
     * expectations of {@link SyslogAppenderBase#start()}.
     */
//     private static class DummySyslogOutputStream extends SyslogOutputStream {

//         @Override
//         public int getSendBufferSize() {
//             // Return a harmless default value.
//             return 0;
//         }

//         @Override
//         public void setSendBufferSize(int size) {
//             // No‑op for the dummy implementation.
//         }

//         @Override
//         public void write(int b) throws IOException {
//             // No actual I/O required for the test.
//         }

//         @Override
//         public void write(byte[] b, int off, int len) throws IOException {
//             // No actual I/O required for the test.
//         }

//         @Override
//         public void close() throws IOException {
//             // No resources to release.
//         }
    }

    /**
     * Minimal {@link SyslogOutputStream} implementation that satisfies the
     * expectations of {@link SyslogAppenderBase#start()}.
     */
//     private static class DummySyslogOutputStream extends SyslogOutputStream {

        @Override
        public int getSendBufferSize() {
            // Return a harmless default value.
            return 0;
        }

        @Override
        public void setSendBufferSize(int size) {
            // No‑op for the dummy implementation.
        }

        @Override
        public void write(int b) throws IOException {
            // No actual I/O required for the test.
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            // No actual I/O required for the test.
        }

        @Override
        public void close() throws IOException {
            // No resources to release.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh appender and a clean context before each test.
        appender = new TestSyslogAppender();
        context = new ContextBase();
//         appender.setContext(context);
        // Ensure the status manager is empty at the start of each test.
        StatusManager sm = context.getStatusManager();
        sm.clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any resources (none in this minimal subclass).
//         appender.stop();
    }

    /**
     * Helper that extracts all WARN messages from the status manager.
     */
    private List<Status> getWarnStatuses() {
        StatusManager sm = context.getStatusManager();
        return sm.getCopyOfStatusList().stream().filter(s -> s.getLevel() == Status.WARN).toList();
    }

    /**
     * Supplies a {@code null} layout and a Mockito mock layout for the parameterized test.
     */
    private static Stream<Layout<Object>> layoutProvider() {
        Layout<Object> mockLayout = mock(Layout.class);
        return Stream.of(mockLayout, null);
    }

//     @Test
//     void setLayoutAddsWarning(@Mock Layout<Object> mockLayout) {
//         // WHEN: the user attempts to set a layout directly
//         appender.setLayout(mockLayout);
//         // THEN: a warning status should be recorded containing the specific URL
//         StatusManager sm = context.getStatusManager();
//         List<Status> statusList = sm.getCopyOfStatusList();
//         assertFalse(statusList.isEmpty(), "Expected at least one status entry");
//         boolean warningFound = statusList.stream().anyMatch(s -> s.getLevel() == Status.WARN && s.getMessage().contains(SyslogAppenderBase.SYSLOG_LAYOUT_URL) && s.getMessage().contains("cannot be set directly"));
//         assertTrue(warningFound, "Expected a WARN status about layout being non‑settable");
//     }

    /**
     * Parameterized test that verifies a warning is logged and the internal layout
     * field stays {@code null} for both a non‑null layout and a {@code null} layout.
     */
//     @ParameterizedTest
//     @MethodSource("layoutProvider")
//     void setLayoutLogsWarningAndKeepsLayoutNull(Layout<Object> suppliedLayout) {
//         // WHEN: user tries to set a layout (could be null or a mock)
//         appender.setLayout(suppliedLayout);
//         // THEN: a single WARN status containing the expected message is recorded
//         List<Status> warns = getWarnStatuses();
//         assertEquals(1, warns.size(), "Exactly one WARN status should be recorded per call to setLayout");
//         String msg = warns.get(0).getMessage();
//         assertTrue(msg.contains("The layout of a SyslogAppender cannot be set directly"), "Warning message must explain that the layout cannot be set directly");
//         assertTrue(msg.contains(SyslogAppenderBase.SYSLOG_LAYOUT_URL), "Warning message must contain the documentation URL");
//         // AND: the internal layout field has not been altered
//         assertNull(appender.layout, "Internal layout field must remain null");
//     }

    /**
     * Invokes {@code setLayout} twice and checks that two separate WARN statuses are recorded.
     */
//     @Test
//     void setLayoutMultipleCallsLogsMultipleWarnings() {
//         Layout<Object> mockLayout = mock(Layout.class);
//         // First call
//         appender.setLayout(mockLayout);
//         // Second call
//         appender.setLayout(mockLayout);
//         List<Status> warns = getWarnStatuses();
//         assertEquals(2, warns.size(), "Two WARN statuses should be present after two calls to setLayout");
//         // Verify each warning contains the expected fragments
//         for (Status s : warns) {
//             String msg = s.getMessage();
//             assertTrue(msg.contains("The layout of a SyslogAppender cannot be set directly"));
//             assertTrue(msg.contains(SyslogAppenderBase.SYSLOG_LAYOUT_URL));
//         }
//         // Layout must still be null
//         assertNull(appender.layout, "Internal layout field must remain null after multiple calls");
//     }

    /**
     * Starts the appender, then calls {@code setLayout}. The appender must stay in the
     * STARTED state and the same warning behavior must apply.
     */
//     @Test
//     void setLayoutAfterStartDoesNotAffectState() {
//         // GIVEN: the appender is started
//         appender.start();
//         assertTrue(appender.isStarted(), "Appender should be STARTED before calling setLayout");
//         // WHEN: setLayout is invoked after start
//         Layout<Object> mockLayout = mock(Layout.class);
//         appender.setLayout(mockLayout);
//         // THEN: a warning is logged
//         List<Status> warns = getWarnStatuses();
//         assertEquals(1, warns.size(), "A single WARN status should be recorded when setLayout is called after start");
//         String msg = warns.get(0).getMessage();
//         assertTrue(msg.contains("The layout of a SyslogAppender cannot be set directly"));
//         assertTrue(msg.contains(SyslogAppenderBase.SYSLOG_LAYOUT_URL));
//         // AND: internal layout field stays null
//         assertNull(appender.layout, "Internal layout field must remain null after start");
//         // AND: the appender remains started
//         assertTrue(appender.isStarted(), "Appender must remain STARTED after setLayout");
//     }
}