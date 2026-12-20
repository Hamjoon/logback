package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getSuffixPattern_16_SBDTest {

    @Test
    public void testGetSuffixPattern() {
        // Provide a minimal concrete implementation of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            public String getFacility() {
                // Return any valid facility name; the actual value is irrelevant for this test
                return "LOCAL0";
            }

            @Override
            public int getSeverityForEvent(Object eventObject) {
                // Return a dummy severity; the actual value is irrelevant for this test
                return 6; // INFO severity
            }
        };

        // Verify the default suffix pattern (as defined by Logback) is "%msg"
        assertEquals("%msg", appender.getSuffixPattern());

        // Change the suffix pattern and verify the getter reflects the new value
        String customPattern = "%date %msg";
        appender.setSuffixPattern(customPattern);
        assertEquals(customPattern, appender.getSuffixPattern());
    }
}
