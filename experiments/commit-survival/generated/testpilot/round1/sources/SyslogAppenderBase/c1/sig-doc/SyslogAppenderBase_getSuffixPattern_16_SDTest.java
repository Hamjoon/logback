package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getSuffixPattern_16_SDTest {

    @Test
    public void testGetSuffixPattern() {
        // Create a minimal concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected String buildHeader(Object eventObject) {
                // No header needed for this test
                return "";
            }
        };

        // Verify the default suffix pattern is the line separator defined in CoreConstants
        assertEquals(CoreConstants.LINE_SEPARATOR, appender.getSuffixPattern());

        // Change the suffix pattern and verify the getter reflects the new value
        String customSuffix = "CUSTOM_SUFFIX";
        appender.setSuffixPattern(customSuffix);
        assertEquals(customSuffix, appender.getSuffixPattern());
    }
}
