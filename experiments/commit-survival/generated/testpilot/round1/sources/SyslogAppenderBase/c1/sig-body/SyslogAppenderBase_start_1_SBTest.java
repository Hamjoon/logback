package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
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
     * A concrete subclass of {@link SyslogAppenderBase} that supplies a mock
     * {@link SyslogOutputStream} and a simple layout. This allows us to exercise
     * the {@code start()} logic without performing any real network I/O.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        protected SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // Mock a SyslogOutputStream whose send‑buffer size is 1024 bytes.
            SyslogOutputStream mockSos = Mockito.mock(SyslogOutputStream.class);
            Mockito.when(mockSos.getSendBufferSize()).thenReturn(1024);
            return mockSos;
        }

        @Override
        protected Layout<Object> buildLayout() {
            // A trivial layout that just returns a constant string.
            Layout<Object> mockLayout = Mockito.mock(Layout.class);
            Mockito.when(mockLayout.doLayout(Mockito.any())).thenReturn("test-message");
            return mockLayout;
        }

        // Expose the protected maxMessageSize for assertions.
        public int getMaxMessageSize() {
            return this.maxMessageSize;
        }
    }

    @Test
    public void testStart() {
        // Arrange: create the concrete appender and configure the mandatory fields.
        TestSyslogAppender appender = new TestSyslogAppender();
        appender.setFacilityStr("LOCAL0");   // mandatory option
        appender.setMaxMessageSize(0);       // trigger defaulting logic

        // Act: invoke the method under test.
        appender.start();

        // Assert: the appender should be started.
        assertTrue("Appender should be started", appender.isStarted());

        // The mock SyslogOutputStream reports a send‑buffer size of 1024,
        // therefore maxMessageSize must be set to that value (or the limit,
        // whichever is smaller). The limit defined in SyslogAppenderBase is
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
