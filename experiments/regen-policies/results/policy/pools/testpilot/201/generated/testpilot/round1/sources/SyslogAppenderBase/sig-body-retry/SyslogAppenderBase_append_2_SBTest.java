package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;

import static org.junit.Assert.*;

public class SyslogAppenderBase_append_2_SBTest {

    /**
     * Tests the protected {@code append(E)} method of {@link SyslogAppenderBase}.
     * <p>
     * The test verifies three behaviours in a single test method:
     * <ul>
     *   <li>When the appender is started, the layout is invoked and the resulting
     *       message is written to the underlying {@code OutputStream}.</li>
     *   <li>If the formatted message exceeds {@code maxMessageSize}, it is truncated
     *       before being written.</li>
     *   <li>If the layout returns {@code null}, nothing is written to the stream.</li>
     * </ul>
     */
    @Test
    public void testAppend() throws Exception {
        // --- Arrange ---------------------------------------------------------
        // a byte array output stream to capture what the appender writes
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // mock layout that will be asked to format the event object
        @SuppressWarnings("unchecked")
        Layout<String> layout = Mockito.mock(Layout.class);
        // first call returns a 12‑character string, second call returns null
        Mockito.when(layout.doLayout(Mockito.anyString()))
                .thenReturn("ABCDEFGHIJKL")   // 12 chars, will be truncated
                .thenReturn(null);            // second invocation returns null

        // mock SyslogOutputStream that forwards written bytes to the ByteArrayOutputStream
        SyslogOutputStream sosMock = Mockito.mock(SyslogOutputStream.class);
        Mockito.doAnswer(invocation -> {
            byte[] b = invocation.getArgument(0);
            int off = invocation.getArgument(1);
            int len = invocation.getArgument(2);
            baos.write(b, off, len);
            return null;
        }).when(sosMock).write(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());

        // concrete test appender (SyslogAppenderBase is abstract)
        TestSyslogAppender appender = new TestSyslogAppender();
        appender.setLayout(layout);
        appender.setCharset(Charset.forName("UTF-8"));
        appender.setMaxMessageSize(5);          // force truncation to 5 bytes
        appender.setSyslogOutputStream(sosMock);
        appender.start();                       // marks the appender as started

        // --- Act -------------------------------------------------------------
        // first append – layout returns a non‑null string longer than maxMessageSize
        appender.append("first-event");

        // --- Assert ----------------------------------------------------------
        // only the first 5 characters should have been written
        String written = baos.toString("UTF-8");
        assertEquals("ABCDE", written);

        // reset the stream for the second scenario
        baos.reset();

        // second append – layout returns null, nothing should be written
        appender.append("second-event");
        assertEquals(0, baos.size());

        // verify that layout.doLayout was called exactly twice (once per append)
        Mockito.verify(layout, Mockito.times(2)).doLayout(Mockito.anyString());
    }

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} for testing.
     * It supplies the abstract {@code getSyslogHost()} and {@code getSeverityForEvent(Object)}
     * methods and a package‑private setter for the {@code SyslogOutputStream} used by
     * {@code append(E)}.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        // expose a way to inject the SyslogOutputStream used by the base class
        void setSyslogOutputStream(SyslogOutputStream sos) {
            this.sos = sos;
        }

        @Override
        public String getSyslogHost() {
            return "localhost";
        }

        @Override
        protected int getSeverityForEvent(String eventObject) {
            // severity is irrelevant for this test; return a dummy value
            return 0;
        }
    }
}
