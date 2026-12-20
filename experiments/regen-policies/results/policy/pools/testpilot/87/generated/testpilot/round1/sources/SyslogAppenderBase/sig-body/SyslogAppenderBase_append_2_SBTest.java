package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import org.mockito.Mockito;

/**
 * Tests the protected {@code append(E)} method of {@link SyslogAppenderBase}.
 */
public class SyslogAppenderBase_append_2_SBTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and exercise the protected {@code append} method.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {
        void setOutputStream(ByteArrayOutputStream os) {
            this.sos = os;
        }

        @Override
        protected String getRemoteHost() {
            return "localhost";
        }

        @Override
        protected int getPort() {
            return 514;
        }
    }

    @Test
    public void testAppend() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – mock a Layout that returns a long message for one event and
        // null for another.
        // --------------------------------------------------------------------
        Layout<String> layout = Mockito.mock(Layout.class);
        String longMessage = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"; // 26 chars
        Mockito.when(layout.doLayout("event")).thenReturn(longMessage);
        Mockito.when(layout.doLayout("nullEvent")).thenReturn(null);

        TestSyslogAppender appender = new TestSyslogAppender();
        appender.setLayout(layout);
        appender.setCharset(StandardCharsets.UTF_8);
        appender.setMaxMessageSize(10);               // we expect truncation to 10 chars
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        appender.start();                             // marks the appender as started

        // --------------------------------------------------------------------
        // Act – first append (message longer than maxMessageSize)
        // --------------------------------------------------------------------
        appender.append("event");

        // --------------------------------------------------------------------
        // Assert – the output stream contains the truncated message
        // --------------------------------------------------------------------
        byte[] written = baos.toByteArray();
        assertEquals("Message should be truncated to maxMessageSize", 10, written.length);
        assertEquals("ABCDEFGHIJ", new String(written, StandardCharsets.UTF_8));

        // --------------------------------------------------------------------
        // Act – second append where layout returns null (nothing should be written)
        // --------------------------------------------------------------------
        appender.append("nullEvent");

        // --------------------------------------------------------------------
        // Assert – output stream size unchanged and layout interactions verified
        // --------------------------------------------------------------------
        assertEquals("No additional bytes should be written when layout returns null",
                10, baos.size());

        Mockito.verify(layout).doLayout("event");
        Mockito.verify(layout).doLayout("nullEvent");
    }
}
