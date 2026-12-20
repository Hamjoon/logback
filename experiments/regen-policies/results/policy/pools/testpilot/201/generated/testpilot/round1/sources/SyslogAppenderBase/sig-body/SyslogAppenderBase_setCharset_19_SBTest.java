package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setCharset_19_SBTest {

    /**
     * Verify that {@link SyslogAppenderBase#setCharset(Charset)} correctly stores the
     * supplied charset in the protected {@code charset} field.
     */
    @Test
    public void testSetCharset() {
        // Arrange: create a concrete instance of the abstract SyslogAppenderBase
        TestAppender appender = new TestAppender();

        // Act: set a known charset
        Charset expected = StandardCharsets.UTF_8;
        appender.setCharset(expected);

        // Assert: the internal charset field reflects the value we set
        assertSame("Charset should be stored unchanged", expected, appender.getCharset());
    }

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} required for testing.
     * All abstract methods are given dummy implementations because the test only
     * exercises the {@code setCharset} method.
     */
    private static class TestAppender extends SyslogAppenderBase<Object> {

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
            return "";
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op: not needed for this test
        }

        // Expose the protected charset field for verification
        public Charset getCharset() {
            return this.charset;
        }
    }
}
