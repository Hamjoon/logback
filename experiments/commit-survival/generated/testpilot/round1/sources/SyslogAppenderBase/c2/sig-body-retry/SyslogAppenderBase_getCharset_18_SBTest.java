package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.nio.charset.Charset;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SyslogAppenderBase_getCharset_18_SBTest {

    // Minimal concrete implementation of the abstract SyslogAppenderBase
    private static class TestAppender extends SyslogAppenderBase<Object> {
        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 514;
        }

        // Required abstract method – provide a simple stub implementation
        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return INFO severity (6) for all events – the actual value is irrelevant for this test
            return 6;
        }
    }

    @Test
    public void testGetCharset() {
        TestAppender appender = new TestAppender();

        // By default the charset field is null
        assertThat("Default charset should be null", appender.getCharset(), nullValue());

        // Set a known charset and verify that getCharset returns the same instance
        String charsetName = "UTF-8";
        Charset charset = Charset.forName(charsetName);
        appender.setCharset(charset);
        Charset expected = charset;
        Charset actual = appender.getCharset();

        assertThat("Charset after setting should match the expected value", actual, is(expected));
    }
}
