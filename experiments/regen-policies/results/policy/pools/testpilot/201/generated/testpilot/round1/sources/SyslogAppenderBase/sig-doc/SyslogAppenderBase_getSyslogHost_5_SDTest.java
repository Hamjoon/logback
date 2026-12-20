package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getSyslogHost_5_SDTest {

    @Test
    public void testGetSyslogHost() {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected int getFacility() {
                // Dummy facility value; not relevant for this test
                return 0;
            }

            @Override
            protected String getMessageSuffix() {
                // No suffix needed for this test
                return "";
            }

            @Override
            protected int getSeverity(Object eventObject) {
                // Dummy severity; not relevant for this test
                return 0;
            }
        };

        // Verify the default syslog host (should be CoreConstants.DEFAULT_HOST, i.e., "localhost")
        assertEquals(CoreConstants.DEFAULT_HOST, appender.getSyslogHost());

        // Change the syslog host and verify the getter reflects the new value
        String customHost = "192.168.1.100";
        appender.setSyslogHost(customHost);
        assertEquals(customHost, appender.getSyslogHost());
    }
}
