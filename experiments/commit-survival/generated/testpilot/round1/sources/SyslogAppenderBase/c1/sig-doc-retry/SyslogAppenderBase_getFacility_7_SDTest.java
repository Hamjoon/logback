package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getFacility_7_SDTest {

    @Test
    public void testGetFacility() {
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
            protected int getSeverityForEvent(Object eventObject) {
                // Return a default severity (e.g., INFO = 6) – the actual value is irrelevant for this test
                return 6;
            }

            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }
        };

        // 1. Verify the default facility (Logback defaults to "USER")
        assertEquals("USER", appender.getFacility());

        // 2. Change the facility and verify the getter reflects the change
        appender.setFacility("LOCAL0");
        assertEquals("LOCAL0", appender.getFacility());

        // 3. Set another valid facility and verify again
        appender.setFacility("DAEMON");
        assertEquals("DAEMON", appender.getFacility());
    }
}
