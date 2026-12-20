package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests the {@code stop()} method of {@link SyslogAppenderBase}.
 */
public class SyslogAppenderBase_stop_15_STest {

    @Test
    public void testStop() throws Exception {
        // Create a concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            public String getFacility() {
                // Return a dummy facility – the actual value is irrelevant for this test
                return "LOCAL0";
            }

            @Override
            public int getSeverityForEvent(Object event) {
                // Return a dummy severity – not used in this test
                return 0;
            }
        };

        // Mock the SyslogOutputStream that the appender would normally use
        SyslogOutputStream mockOutputStream = Mockito.mock(SyslogOutputStream.class);
        // Inject the mock into the private field 'syslogOutputStream'
        Field outField = SyslogAppenderBase.class.getDeclaredField("syslogOutputStream");
        outField.setAccessible(true);
        outField.set(appender, mockOutputStream);

        // Force the appender into the "started" state so that stop() performs its work
        Field startedField = AppenderBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(appender, true);
        assertTrue("Pre‑condition: appender must be started", appender.isStarted());

        // Invoke the method under test
        appender.stop();

        // Verify that the output stream was closed exactly once
        verify(mockOutputStream, times(1)).close();

        // After stop() the appender should report that it is no longer started
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
    }
}
