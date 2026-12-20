package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SyslogAppenderBase_postProcess_3_SBTest {

    /**
     * The default implementation of {@code SyslogAppenderBase#postProcess(Object, OutputStream)}
     * is a no‑op. This test verifies that invoking the method does **not** modify the supplied
     * {@link OutputStream} and does not close it, i.e. the stream remains usable after the call.
     */
    @Test
    public void testPostProcess() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – a concrete SyslogAppenderBase instance and a pre‑filled stream
        // --------------------------------------------------------------------
        DummySyslogAppender appender = new DummySyslogAppender();

        // some arbitrary payload that we expect to stay untouched
        byte[] initialBytes = "initial‑payload".getBytes("UTF-8");
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        baos.write(initialBytes);

        // a dummy event – the concrete type is irrelevant for the base implementation
        Object dummyEvent = new Object();

        // --------------------------------------------------------------------
        // Act – invoke the protected postProcess method via reflection
        // --------------------------------------------------------------------
        Method postProcess = SyslogAppenderBase.class
                .getDeclaredMethod("postProcess", Object.class, OutputStream.class);
        postProcess.setAccessible(true);
        postProcess.invoke(appender, dummyEvent, baos);

        // --------------------------------------------------------------------
        // Assert – the stream content is unchanged and the stream is still open
        // --------------------------------------------------------------------
        byte[] afterBytes = baos.toByteArray();
        assertArrayEquals("postProcess must not alter the stream contents", initialBytes, afterBytes);

        // The stream should still be writable; if it were closed an IOException would be thrown
        byte[] extra = "more".getBytes("UTF-8");
        baos.write(extra);
        byte[] finalBytes = baos.toByteArray();
        byte[] expected = new byte[initialBytes.length + extra.length];
        System.arraycopy(initialBytes, 0, expected, 0, initialBytes.length);
        System.arraycopy(extra, 0, expected, initialBytes.length, extra.length);
        assertArrayEquals("Stream must remain usable after postProcess", expected, finalBytes);
    }

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} required for testing.
     */
    private static class DummySyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 514;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test
        }

        @Override
        public void start() {
            // No‑op – we never start the appender in this unit test
        }

        @Override
        public void stop() {
            // No‑op
        }

        @Override
        public void setLayout(Layout<Object> layout) {
            // No‑op – layout is irrelevant for postProcess
        }

        // --------------------------------------------------------------------
        // The abstract methods introduced in newer Logback versions
        // --------------------------------------------------------------------
        @Override
        public int getSeverityForEvent(Object eventObject) {
            // Return a default severity (e.g., LOG_INFO). The exact value is irrelevant
            // for the postProcess test because the method does not use it.
            return 0;
        }

        @Override
        public int getFacility() {
            // Return a default facility (e.g., LOG_USER). The exact value is irrelevant.
            return 0;
        }
    }
}
