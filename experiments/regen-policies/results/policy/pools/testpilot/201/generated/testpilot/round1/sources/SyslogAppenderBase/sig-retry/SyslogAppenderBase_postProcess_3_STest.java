package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code postProcess(Object, OutputStream)} method of
 * {@link SyslogAppenderBase}. The implementation in {@code SyslogAppenderBase}
 * is a no‑op, therefore the output stream must remain unchanged after the call.
 */
public class SyslogAppenderBase_postProcess_3_STest {

    /**
     * A minimal concrete subclass that simply exposes the protected {@code postProcess}
     * method for testing.
     */
    private static class TestableSyslogAppender extends SyslogAppenderBase<Object> {
        // Abstract methods from SyslogAppenderBase are given dummy implementations.
        @Override public String getFacility() { return null; }
        @Override public String getSyslogHost() { return null; }
        @Override public int getPort() { return 0; }
        @Override public String getSuffixPattern() { return null; }

        // The abstract method that was missing in the original test.
        @Override
        public Severity getSeverityForEvent(Object event) {
            // Not used in this test – returning null is acceptable.
            return null;
        }

        // No‑op start/stop – not needed for this test.
        @Override public void start() {}
        @Override public void stop() {}

        // Public wrapper to invoke the protected method.
        void invokePostProcess(Object event, ByteArrayOutputStream os) {
            postProcess(event, os);
        }
    }

    @Test
    public void testPostProcess() throws IOException {
        // Arrange: create a testable appender and a stream that already contains data.
        TestableSyslogAppender appender = new TestableSyslogAppender();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        baos.write("pre‑existing".getBytes(StandardCharsets.UTF_8));
        int sizeBefore = baos.size();

        // Act: invoke the protected postProcess method.
        appender.invokePostProcess(new Object(), baos);

        // Assert: the stream must be unchanged (no line separator or other bytes added).
        int sizeAfter = baos.size();
        assertEquals("SyslogAppenderBase.postProcess should not modify the stream", sizeBefore, sizeAfter);
        // Also verify the content is exactly what we wrote initially.
        assertEquals("pre‑existing", baos.toString(StandardCharsets.UTF_8.name()));
    }
}
