package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class SyslogAppenderBase_append_2_SBTest {

    /**
     * Concrete SyslogAppenderBase used only for testing. It exposes the
     * {@code sos} field via the constructor and records whether {@code postProcess}
     * was invoked.
     */
    private static class TestAppender extends SyslogAppenderBase<String> {
        private final ByteArrayOutputStream output;
        boolean postProcessed = false;
        String postProcessedEvent = null;

        TestAppender(ByteArrayOutputStream output) {
            this.output = output;
        }

        @Override
        protected void postProcess(String eventObject, java.io.OutputStream outputStream) {
            postProcessed = true;
            postProcessedEvent = eventObject;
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

        // spy on a real ByteArrayOutputStream so we can verify flush() is called
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        ByteArrayOutputStream spyOut = Mockito.spy(realOut);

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
        ByteArrayOutputStream spyOut2 = Mockito.spy(realOut2);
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
