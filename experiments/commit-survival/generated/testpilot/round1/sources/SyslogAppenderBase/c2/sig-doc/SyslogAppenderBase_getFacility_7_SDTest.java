package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getFacility_7_SDTest {

    @Test
    public void testGetFacility() {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase
        class TestAppender extends SyslogAppenderBase<Object> {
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
                // No‑op for testing
            }
        }

        TestAppender appender = new TestAppender();

        // By default the facility should be "USER"
        assertEquals("USER", appender.getFacility());

        // Change the facility and verify the getter reflects the new value
        appender.setFacility("LOCAL0");
        assertEquals("LOCAL0", appender.getFacility());
    }
}
