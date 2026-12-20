package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setSuffixPattern_17_SBDTest {

    @Test
    public void testSetSuffixPattern() {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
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
            public String getStackTracePattern() {
                return null;
            }

            @Override
            public Layout<Object> getLayout() {
                return null;
            }

            @Override
            protected void append(Object eventObject) {
                // No‑op for this test
            }
        };

        // Verify default is null
        assertNull("Initial suffixPattern should be null", appender.getSuffixPattern());

        // Set a non‑null pattern and verify
        String pattern = "%msg%newline";
        appender.setSuffixPattern(pattern);
        assertEquals("suffixPattern should be set to the provided value", pattern, appender.getSuffixPattern());

        // Set null and verify it clears the field
        appender.setSuffixPattern(null);
        assertNull("suffixPattern should be null after setting null", appender.getSuffixPattern());
    }
}
