package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.assertFalse;
import static org.mockito.Mockito.times;

/**
 * Tests the {@code stop()} implementation of {@link SyslogAppenderBase}.
 * It verifies that the underlying {@code OutputStream} (sos) is closed
 * and that the appender's started flag is cleared (i.e., {@code isStarted()}
 * returns {@code false}) after the call.
 */
public class SyslogAppenderBase_stop_15_SBTest {

    @Test
    public void testStop() throws Exception {
        // Create a real SyslogAppenderBase instance but with all abstract methods
        // supplied by Mockito (CALLS_REAL_METHODS) so that the concrete stop()
        // implementation is executed.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Mock the OutputStream that SyslogAppenderBase would write to.
        OutputStream mockOs = Mockito.mock(OutputStream.class);

        // Inject the mock OutputStream into the protected 'sos' field.
        Field sosField = SyslogAppenderBase.class.getDeclaredField("sos");
        sosField.setAccessible(true);
        sosField.set(appender, mockOs);

        // Mark the appender as started (the 'started' flag lives in AppenderBase).
        Field startedField = AppenderBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.setBoolean(appender, true);

        // Invoke the method under test.
        appender.stop();

        // Verify that the OutputStream was closed exactly once.
        Mockito.verify(mockOs, times(1)).close();

        // Verify that the appender reports it is no longer started.
        assertFalse(appender.isStarted());
    }
}
