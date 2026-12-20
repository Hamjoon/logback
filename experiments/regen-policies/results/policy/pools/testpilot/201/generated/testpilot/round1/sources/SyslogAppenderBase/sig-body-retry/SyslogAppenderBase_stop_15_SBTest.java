package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code stop()} implementation of {@link SyslogAppenderBase}.
 * It verifies that the underlying {@code SyslogOutputStream} is closed and that the
 * appender's lifecycle state is correctly updated by the call to {@code super.stop()}.
 */
public class SyslogAppenderBase_stop_15_SBTest {

    @Test
    public void testStop() throws Exception {
        // Arrange: create a mock SyslogOutputStream and a minimal concrete SyslogAppenderBase
        SyslogOutputStream mockOut = Mockito.mock(SyslogOutputStream.class);

        SyslogAppenderBase<String> appender = new SyslogAppenderBase<String>() {
            @Override
            public String getRemoteHost()   { return "localhost"; }

            @Override
            public int getPort()            { return 514; }

            @Override
            public String getFacility()     { return "LOCAL0"; }

            @Override
            public String getSuffixPattern(){ return ""; }

            @Override
            public Layout<String> getLayout(){ return null; }

            @Override
            public int getSeverityForEvent(String event) { return 0; } // dummy severity
        };

        // Directly set the protected fields (test class is in the same package)
        appender.sos = mockOut; // the stream that should be closed

        // The 'started' flag lives in AppenderBase (different package), so set it via reflection
        Field startedField = AppenderBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.setBoolean(appender, true); // simulate a started appender

        // Act: invoke the method under test
        appender.stop();

        // Assert: the stream was closed and the appender is no longer started
        Mockito.verify(mockOut).close();
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
    }
}
