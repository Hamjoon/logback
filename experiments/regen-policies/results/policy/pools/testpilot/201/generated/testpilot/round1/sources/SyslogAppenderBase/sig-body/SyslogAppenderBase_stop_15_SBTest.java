package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import java.io.OutputStream;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code stop()} implementation of {@link SyslogAppenderBase}.
 * It verifies that the underlying {@code OutputStream} is closed and that the
 * appender's lifecycle state is correctly updated by the call to {@code super.stop()}.
 */
public class SyslogAppenderBase_stop_15_SBTest {

    @Test
    public void testStop() throws Exception {
        // Arrange: create a mock OutputStream and a minimal concrete SyslogAppenderBase
        OutputStream mockOut = Mockito.mock(OutputStream.class);

        SyslogAppenderBase<String> appender = new SyslogAppenderBase<String>() {
            @Override public String getRemoteHost()   { return "localhost"; }
            @Override public int    getPort()        { return 514; }
            @Override public String getFacility()    { return "LOCAL0"; }
            @Override public String getSuffixPattern(){ return ""; }
            @Override public Layout<String> getLayout(){ return null; }
        };

        // Directly set the protected fields (test class is in the same package)
        appender.sos = mockOut;      // the stream that should be closed
        appender.started = true;    // simulate a started appender

        // Act: invoke the method under test
        appender.stop();

        // Assert: the stream was closed and the appender is no longer started
        Mockito.verify(mockOut).close();
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
    }
}
