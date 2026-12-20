package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractSocketAppender_start_1_STest {

    // Minimal concrete implementation of the abstract class
    private static class TestAppender extends AbstractSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing start()
        }

        @Override
        protected ProtocolSocketFactory getPST() {
            // No real socket factory is needed for the start() tests
            return null;
        }
    }

    @Test
    public void testStart() {
        // -------------------------------------------------
        // 1. Happy path – remoteHost and port are set correctly
        // -------------------------------------------------
        TestAppender happy = new TestAppender();
        happy.setContext(new ContextBase());
        happy.setRemoteHost("localhost");
        happy.setPort(12345);
        happy.start();
        assertTrue("Appender should be started when host and port are valid", happy.isStarted());

        // -------------------------------------------------
        // 2. Missing remoteHost – should not start and log an error
        // -------------------------------------------------
        TestAppender noHost = new TestAppender();
        noHost.setContext(new ContextBase());
        noHost.setPort(12345);               // host is NOT set
        noHost.start();
        assertFalse("Appender must NOT be started when remoteHost is missing", noHost.isStarted());

        List<Status> noHostStatus = ((ContextBase) noHost.getContext())
                .getStatusManager()
                .getCopyOfStatusList();
        assertThat("An error status about missing remote host must be recorded",
                noHostStatus,
                hasItem(hasProperty("message", containsString("No remote host"))));

        // -------------------------------------------------
        // 3. Missing port – should not start and log an error
        // -------------------------------------------------
        TestAppender noPort = new TestAppender();
        noPort.setContext(new ContextBase());
        noPort.setRemoteHost("localhost");   // port is NOT set (defaults to 0)
        noPort.start();
        assertFalse("Appender must NOT be started when port is missing or non‑positive", noPort.isStarted());

        List<Status> noPortStatus = ((ContextBase) noPort.getContext())
                .getStatusManager()
                .getCopyOfStatusList();
        assertThat("An error status about missing port must be recorded",
                noPortStatus,
                hasItem(hasProperty("message", containsString("No port"))));
    }
}
