package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setPort_10_STest {

    @Test
    public void testSetPort() {
        // SyslogAppenderBase is a concrete class; we can instantiate it directly.
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<>();

        int expectedPort = 12345;
        appender.setPort(expectedPort);

        // Verify that the port field was updated correctly.
        assertEquals("The port should be set to the value supplied to setPort()", 
                     expectedPort, appender.getPort());
    }
}
