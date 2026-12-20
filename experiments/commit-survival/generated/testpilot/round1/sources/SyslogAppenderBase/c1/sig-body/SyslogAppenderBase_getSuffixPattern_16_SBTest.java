package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getSuffixPattern_16_SBTest {

    /**
     * Minimal concrete implementation of the abstract {@link SyslogAppenderBase}
     * required for testing the {@code getSuffixPattern()} method.
     */
    private static class DummySyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        protected String getRemoteHost() {
            return "localhost";
        }

        @Override
        protected int getPort() {
            return 514;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are not testing actual appending behaviour.
        }
    }

    @Test
    public void testGetSuffixPattern() {
        DummySyslogAppender appender = new DummySyslogAppender();

        // By default the suffix pattern should be the line separator constant.
        assertEquals(CoreConstants.LINE_SEPARATOR, appender.getSuffixPattern());

        // Change the suffix pattern via the public setter and verify the getter reflects it.
        String customSuffix = "CUSTOM_SUFFIX";
        appender.setSuffixPattern(customSuffix);
        assertEquals(customSuffix, appender.getSuffixPattern());
    }
}
