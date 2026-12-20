package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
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

        /** Allows the test to inject a mock {@link SyslogOutputStream}. */
        void setSyslogOutputStream(SyslogOutputStream os) {
            this.sos = os;               // {@code sos} is a protected field in the base class
        }

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 514;
        }

        /** Required abstract method – severity is irrelevant for this test. */
        @Override
        protected int getSeverityForEvent(String eventObject) {
            return 6; // INFO (any valid syslog severity)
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

        // --------------------------------------------------------------------
        // Arrange – create a mock SyslogOutputStream that writes into a
        // ByteArrayOutputStream so we can inspect the bytes that the appender
        // writes.
        // --------------------------------------------------------------------
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        SyslogOutputStream mockSos = Mockito.mock(SyslogOutputStream.class);

        // write(byte[])
        Mockito.doAnswer(invocation -> {
            byte[] data = invocation.getArgument(0);
            baos.write(data);
            return null;
        }).when(mockSos).write(Mockito.any(byte[].class));

        // write(int)
        Mockito.doAnswer(invocation -> {
            int b = invocation.getArgument(0);
            baos.write(b);
            return null;
        }).when(mockSos).write(Mockito.anyInt());

        // --------------------------------------------------------------------
        // Create and configure the test appender.
        // --------------------------------------------------------------------
        TestSyslogAppender appender = new TestSyslogAppender();
        appender.setLayout(layout);
        appender.setCharset(StandardCharsets.UTF_8);
        appender.setMaxMessageSize(10);               // we expect truncation to 10 chars
        appender.start();                             // initialises internal state
        appender.setSyslogOutputStream(mockSos);      // replace the real stream with our mock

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
