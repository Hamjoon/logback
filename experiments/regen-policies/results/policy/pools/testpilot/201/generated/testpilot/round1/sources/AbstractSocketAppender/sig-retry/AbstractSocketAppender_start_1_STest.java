package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.io.OutputStream;

import static org.junit.Assert.*;

public class AbstractSocketAppender_start_1_STest {

    /**
     * A minimal concrete implementation of {@link AbstractSocketAppender} so that we can
     * invoke the {@code start()} method. The {@code append} method is a no‑op because
     * the test only concerns the lifecycle handling performed by {@code start()}.
     *
     * {@link AbstractSocketAppender} declares an abstract {@code getPST()} method.
     * For the purpose of this test we simply return {@code null}; the method is never
     * used during the execution of {@code start()}.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        @Override
        protected OutputStream getPST() {
            // Not needed for the start‑up tests – return a dummy value.
            return null;
        }
    }

    @Test
    public void testStart() {
        // ------------------------------------------------------------
        // 1. Happy path – remote host and port are correctly set.
        // ------------------------------------------------------------
        TestSocketAppender appender = new TestSocketAppender();
        appender.setRemoteHost("localhost");
        appender.setPort(12345);
        // start should succeed and the appender must be marked as started
        appender.start();
        assertTrue("Appender should be started when remoteHost and port are set", appender.isStarted());

        // ------------------------------------------------------------
        // 2. Missing remote host – start must fail and the appender must stay stopped.
        // ------------------------------------------------------------
        TestSocketAppender missingHost = new TestSocketAppender();
        missingHost.setPort(12345); // only port is set
        missingHost.start();
        assertFalse("Appender must not start when remoteHost is missing", missingHost.isStarted());

        // ------------------------------------------------------------
        // 3. Missing port – start must fail and the appender must stay stopped.
        // ------------------------------------------------------------
        TestSocketAppender missingPort = new TestSocketAppender();
        missingPort.setRemoteHost("localhost"); // only host is set
        missingPort.start();
        assertFalse("Appender must not start when port is missing or invalid", missingPort.isStarted());

        // ------------------------------------------------------------
        // 4. Invalid port (zero or negative) – start must fail.
        // ------------------------------------------------------------
        TestSocketAppender invalidPort = new TestSocketAppender();
        invalidPort.setRemoteHost("localhost");
        invalidPort.setPort(0); // illegal port
        invalidPort.start();
        assertFalse("Appender must not start when port is zero or negative", invalidPort.isStarted());
    }
}
