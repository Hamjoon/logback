package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

import static org.junit.Assert.assertArrayEquals;

/**
 * Fixed test that provides a concrete minimal implementation of {@link SyslogAppenderBase}
 * satisfying all abstract method requirements.
 */
public class SyslogAppenderBase_postProcess_3_SBTest {

    /**
     * Minimal concrete subclass of {@link SyslogAppenderBase} used only for testing
     * the {@code postProcess} method. All abstract methods are implemented with
     * simple stub values that are sufficient for the test scenario.
     */
    private static class MinimalAppender extends SyslogAppenderBase<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 514;
        }

        @Override
        public String getFacility() {
            return "LOCAL0";
        }

        @Override
        public String getSuffixPattern() {
            return null;
        }

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        /**
         * The concrete implementation required by {@link SyslogAppenderBase}.
         * The actual value is irrelevant for this test, so a constant is returned.
         */
        @Override
        protected int getSeverityForEvent(Object event) {
            return 0; // default severity (not used in the test)
        }
    }

    @Test
    public void testPostProcess() throws Exception {
        // Use the minimal concrete implementation.
        SyslogAppenderBase<Object> appender = new MinimalAppender();

        // Prepare an OutputStream with known content.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        baos.write("initial".getBytes("UTF-8"));
        byte[] before = baos.toByteArray();

        // Invoke postProcess with a non‑null event.
        appender.postProcess(new Object(), (OutputStream) baos);
        // Invoke postProcess with a null event (should be a no‑op as well).
        appender.postProcess(null, (OutputStream) baos);

        // Verify that the OutputStream content has not been altered.
        byte[] after = baos.toByteArray();
        assertArrayEquals("postProcess should not modify the output stream", before, after);
    }
}
