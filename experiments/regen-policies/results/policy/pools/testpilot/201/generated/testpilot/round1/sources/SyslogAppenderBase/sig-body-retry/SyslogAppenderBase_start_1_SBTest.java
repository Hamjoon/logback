package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.util.List;

import static org.junit.Assert.*;

public class SyslogAppenderBase_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a concrete SyslogAppenderBase instance that overrides the
        //    abstract createOutputStream(), buildLayout() and getSeverityForEvent()
        //    methods.
        // --------------------------------------------------------------------
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            public SyslogWriter createOutputStream() throws UnknownHostException, SocketException {
                // Mock the inner SyslogWriter class – it only needs to provide
                // getSendBufferSize() for the start() logic.
                SyslogWriter mockWriter = Mockito.mock(SyslogWriter.class);
                Mockito.when(mockWriter.getSendBufferSize()).thenReturn(1024);
                // The writer is also an OutputStream, but we never write to it in this test.
                return mockWriter;
            }

            @Override
            public Layout<Object> buildLayout() {
                // Return a simple mock layout – its behaviour is irrelevant for this test.
                @SuppressWarnings("unchecked")
                Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
                return mockLayout;
            }

            @Override
            public int getSeverityForEvent(Object eventObject) {
                // The severity is not used in this test, return a dummy value.
                return 0;
            }
        };

        // --------------------------------------------------------------------
        // 2. Prepare the appender's required configuration.
        // --------------------------------------------------------------------
        // a) Set a non‑null facility (the start() method treats a null value as an error).
        Field facilityField = SyslogAppenderBase.class.getDeclaredField("facilityStr");
        facilityField.setAccessible(true);
        facilityField.set(appender, "LOCAL0");

        // b) Ensure charset is null so that start() will initialise it to the default.
        Field charsetField = SyslogAppenderBase.class.getDeclaredField("charset");
        charsetField.setAccessible(true);
        charsetField.set(appender, null);

        // c) Set maxMessageSize to 0 to trigger the default‑size logic.
        Field maxMsgField = SyslogAppenderBase.class.getDeclaredField("maxMessageSize");
        maxMsgField.setAccessible(true);
        maxMsgField.setInt(appender, 0);

        // d) Provide a Context so that status messages are recorded.
        appender.setContext(new ContextBase());

        // --------------------------------------------------------------------
        // 3. Invoke start() – this is the method under test.
        // --------------------------------------------------------------------
        appender.start();

        // --------------------------------------------------------------------
        // 4. Verify the expected outcomes.
        // --------------------------------------------------------------------
        // a) The appender should be started (i.e., super.start() was called).
        assertTrue("Appender should be started", appender.isStarted());

        // b) Charset must have been initialised to the platform default.
        Charset charset = (Charset) charsetField.get(appender);
        assertEquals("Charset should be default charset", Charset.defaultCharset(), charset);

        // c) maxMessageSize should now be set to the minimum of the mocked
        //    datagram size (1024) and the constant limit.
        int maxMessageSize = (int) maxMsgField.get(appender);
        int expected = Math.min(1024, SyslogAppenderBase.MAX_MESSAGE_SIZE_LIMIT);
        assertEquals("maxMessageSize should be defaulted correctly", expected, maxMessageSize);

        // d) No error status should have been recorded.
        StatusManager sm = appender.getContext().getStatusManager();
        List<Status> errors = sm.getCopyOfStatusList();
        boolean hasError = errors.stream().anyMatch(s -> s.getLevel() == Status.ERROR);
        assertFalse("No error status should be present", hasError);
    }
}
