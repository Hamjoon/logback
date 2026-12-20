package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertTrue;

/**
 * Tests the {@link SyslogAppenderBase#start()} method.
 */
public class SyslogAppenderBase_start_1_SBTest {

    /**
     * Concrete {@link SyslogAppenderBase} implementation that supplies a mock
     * {@link SyslogOutputStream} and a trivial layout. This lets us exercise the
     * {@code start()} logic without performing any real network I/O.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        /** Mocked output stream whose send‑buffer size is 1024 bytes. */
        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            SyslogOutputStream mockSos = Mockito.mock(SyslogOutputStream.class);
            Mockito.when(mockSos.getSendBufferSize()).thenReturn(1024);
            return mockSos;
        }

        /** Trivial layout that always returns the same string. */
        @Override
        public Layout<Object> buildLayout() {
            Layout<Object> mockLayout = Mockito.mock(Layout.class);
            Mockito.when(mockLayout.doLayout(Mockito.any())).thenReturn("test-message");
            return mockLayout;
        }

        /** Required abstract method – severity is irrelevant for this test. */
        @Override
        public int getSeverityForEvent(Object event) {
            // INFO severity (6) – any valid value will do.
            return 6;
        }

        /** Expose the protected {@code maxMessageSize} for assertions. */
        public int getMaxMessageSize() {
            return this.maxMessageSize;
        }
    }

    @Test
    public void testStart() {
        // Arrange – create the concrete appender and configure the mandatory fields.
        TestSyslogAppender appender = new TestSyslogAppender();
        // The facility must be set; the public API is {@code setFacility(String)}.
        appender.setFacility("LOCAL0");
        // Trigger the default‑size logic.
        appender.setMaxMessageSize(0);

        // Act – invoke the method under test.
        appender.start();

        // Assert – the appender should be started.
        assertTrue("Appender should be started", appender.isStarted());

        // The mocked {@link SyslogOutputStream} reports a send‑buffer size of 1024,
        // therefore {@code maxMessageSize} must be set to that value (or the limit,
        // whichever is smaller). The limit defined in {@link SyslogAppenderBase} is
        // 1024, so the expected value is 1024.
        assertThat("maxMessageSize should be defaulted to the socket buffer size",
                appender.getMaxMessageSize(), is(1024));

        // Verify that an informational status message about defaulting the
        // maxMessageSize was recorded.
        List<Status> statusList = appender.getStatusManager().getCopyOfStatusList();
        assertThat("Status list should contain an info message about defaulting maxMessageSize",
                statusList,
                hasItem(hasProperty("message", containsString("Defaulting maxMessageSize"))));
    }
}
