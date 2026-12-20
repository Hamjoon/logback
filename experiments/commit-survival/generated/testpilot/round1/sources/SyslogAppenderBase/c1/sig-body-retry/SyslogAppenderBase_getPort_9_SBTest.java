package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getPort_9_SBTest {

    @Test
    public void testGetPort() {
        // SyslogAppender is a concrete implementation of the abstract SyslogAppenderBase
        SyslogAppender<Object> appender = new SyslogAppender<>();

        // Verify the default port (the value defined by Logback – 514)
        assertEquals(514, appender.getPort());

        // Change the port using the public setter and verify the getter reflects the change
        int customPort = 12345;
        appender.setPort(customPort);
        assertEquals(customPort, appender.getPort());
    }
}
