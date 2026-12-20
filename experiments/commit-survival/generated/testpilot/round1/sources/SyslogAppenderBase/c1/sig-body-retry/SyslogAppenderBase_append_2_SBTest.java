package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class SyslogAppenderBase_append_2_SBTest {

    /**
     * A thin wrapper around {@link ByteArrayOutputStream} that pretends to be a
     * {@link SyslogOutputStream}.  All write/flush/close operations are delegated
     * to the underlying {@code ByteArrayOutputStream} so that the test can inspect
     * the bytes that would have been sent to a real syslog server.
     */
    private static class TestSyslogOutputStream extends SyslogOutputStream {
        private final ByteArrayOutputStream delegate;

        TestSyslogOutputStream(ByteArrayOutputStream delegate) {
            // The super‑constructor arguments are irrelevant for the test – they are
            // only needed to satisfy the parent class.
            super("localhost", 0, 0, 0);
            this.delegate = delegate;
        }

        @Override
        public void write(int b) throws IOException {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            delegate.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            delegate.flush();
        }

        @Override
        public void close() throws IOException {
            delegate.close();
        }

        byte[] toByteArray() {
            return delegate.toByteArray();
        }
    }

    /**
     * Concrete {@link SyslogAppenderBase} used only for testing. It exposes the
     * {@code sos} field via the constructor and records whether {@code postProcess}
     * was invoked.
     */
    private static class TestAppender extends SyslogAppenderBase<String> {
        private final TestSyslogOutputStream output;
        boolean postProcessed = false;
        String postProcessedEvent = null;

        TestAppender(TestSyslogOutputStream output) {
            this.output = output;
        }

        @Override
        protected void postProcess(String eventObject, java.io.OutputStream outputStream) {
            postProcessed = true;
            postProcessedEvent = eventObject;
        }

        @Override
        protected int getSeverityForEvent(String eventObject) {
            // For the purpose of this test the severity is irrelevant – return a
            // constant value that satisfies the abstract contract.
            return 0;
        }

        @Override
        public void start() {
            // make the protected OutputStream (sos) point to our test stream
            this.sos = output;
            super.start();
        }
    }

    @Test
    public void testAppend() throws Exception {
        // --------------------------------------------------------------------
        // 1. Verify normal operation when the appender is started
        // --------------------------------------------------------------------
        // mock layout – it will return a long message that must be truncated
        @SuppressWarnings("unchecked")
        Layout<String> layout = Mockito.mock(Layout.class);
        String longMessage = "HelloWorld";               // 10 chars
        Mockito.when(layout.doLayout("event")).thenReturn(longMessage);

        // real output stream that records what is written
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        TestSyslogOutputStream testOut = new TestSyslogOutputStream(realOut);
        // spy on the wrapper so we can verify flush() is called
        TestSyslogOutputStream spyOut = Mockito.spy(testOut);

        TestAppender appender = new TestAppender(spyOut);
        appender.setLayout(layout);
        appender.setCharset(StandardCharsets.UTF_8);
        appender.setMaxMessageSize(5);                  // force truncation to "Hello"
        appender.start();                               // marks the appender as started

        // invoke the method under test
        appender.append("event");

        // the written bytes must be the truncated message
        byte[] expected = "Hello".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("Message should be truncated to maxMessageSize",
                expected, spyOut.toByteArray());

        // verify that the stream was flushed
        Mockito.verify(spyOut).flush();

        // verify that postProcess was called with the original event
        assertTrue("postProcess should have been invoked", appender.postProcessed);
        assertEquals("postProcess should receive the original event",
                "event", appender.postProcessedEvent);

        // --------------------------------------------------------------------
        // 2. Verify that nothing is written when the appender is NOT started
        // --------------------------------------------------------------------
        ByteArrayOutputStream realOut2 = new ByteArrayOutputStream();
        TestSyslogOutputStream testOut2 = new TestSyslogOutputStream(realOut2);
        TestSyslogOutputStream spyOut2 = Mockito.spy(testOut2);

        TestAppender notStartedAppender = new TestAppender(spyOut2);
        notStartedAppender.setLayout(layout);
        notStartedAppender.setCharset(StandardCharsets.UTF_8);
        notStartedAppender.setMaxMessageSize(5);
        // deliberately do NOT call start() – the appender stays stopped

        notStartedAppender.append("event");

        // No interaction with the output stream should have occurred
        Mockito.verifyNoInteractions(spyOut2);
        assertFalse("postProcess must not be called when appender is stopped",
                notStartedAppender.postProcessed);
    }
}
