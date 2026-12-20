package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getSuffixPattern_16_SBDTest {

    @Test
    public void testGetSuffixPattern() {
        // Create a minimal concrete implementation of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            public int getFacility() {
                // Return a dummy facility value; the actual value is irrelevant for this test
                return 0;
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
