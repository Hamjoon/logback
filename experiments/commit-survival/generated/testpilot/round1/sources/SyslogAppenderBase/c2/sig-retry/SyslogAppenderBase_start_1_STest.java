package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#start()}.
 *
 * The test verifies that the appender starts successfully when all required
 * properties (host, port and layout) are supplied and that it does not start
 * when a required property (the layout) is missing.
 */
public class SyslogAppenderBase_start_1_STest {

    @Test
    public void testStart() {
        // -----------------------------------------------------------------
        // 1) Successful start – all required properties are set
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<Object> layout = Mockito.mock(Layout.class);

        SyslogAppenderBase<Object> appenderOk = new SyslogAppenderBase<Object>() {
            // Provide a minimal implementation of the abstract method.
            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a default severity (e.g., INFO = 6) – the exact value
                // is irrelevant for this test because we never actually log.
                return 6;
            }
        };
        appenderOk.setSyslogHost("localhost");
        appenderOk.setPort(514);
        appenderOk.setLayout(layout);

        // The appender should start without errors.
        appenderOk.start();
        assertTrue("Appender should be started when all required fields are set",
                appenderOk.isStarted());

        // -----------------------------------------------------------------
        // 2) Unsuccessful start – layout is missing
        // -----------------------------------------------------------------
        SyslogAppenderBase<Object> appenderMissingLayout = new SyslogAppenderBase<Object>() {
            @Override
            protected int getSeverityForEvent(Object eventObject) {
                return 6;
            }
        };
        appenderMissingLayout.setSyslogHost("localhost");
        appenderMissingLayout.setPort(514);
        // Note: we deliberately do NOT set a layout here.

        appenderMissingLayout.start();
        assertFalse("Appender must NOT be started when layout is missing",
                appenderMissingLayout.isStarted());
    }
}
