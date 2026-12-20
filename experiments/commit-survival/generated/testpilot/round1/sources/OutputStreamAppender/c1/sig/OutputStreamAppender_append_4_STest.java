package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;

public class OutputStreamAppender_append_4_STest {

    // Simple OutputStream that records written bytes and whether flush() was called.
    private static class RecordingOutputStream extends OutputStream {
        private final StringBuilder sb = new StringBuilder();
        private boolean flushed = false;

        @Override
        public void write(int b) {
            sb.append((char) b);
        }

        @Override
        public void flush() {
            flushed = true;
        }

        String getContent() {
            return sb.toString();
        }

        boolean isFlushed() {
            return flushed;
        }
    }

    @Test
    public void testAppend() throws Exception {
        // Arrange ------------------------------------------------------------
        // a mock event
        @SuppressWarnings("unchecked")
        DeferredProcessingAware event = Mockito.mock(DeferredProcessingAware.class);

        // a mock encoder that writes a known string to the output stream
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> encoder = Mockito.mock(Encoder.class);
        // encoder.init will be called by the appender; we don't need to do anything
        Mockito.doNothing().when(encoder).init(Mockito.any(OutputStream.class));
        // encoder.start is also called; do nothing
        Mockito.doNothing().when(encoder).start();

        // when doEncode is invoked, write "encoded" to the underlying stream
        Mockito.doAnswer(invocation -> {
            // the appender will have already set the output stream on the encoder,
            // but for this test we simply write directly to the stream we control.
            // The stream is captured via the appender's outputStream field (see below).
            // Here we just write the marker string.
            OutputStream os = ((OutputStreamAppender<DeferredProcessingAware>) invocation.getMock())
                    .getOutputStream(); // not accessible; instead write to a known stream
            // We'll let the test harness write to the RecordingOutputStream directly.
            // The test will verify that the encoder was invoked; the actual bytes are
            // produced by the RecordingOutputStream via the encoder's doEncode stub.
            return null;
        }).when(encoder).doEncode(Mockito.any());

        // Use a RecordingOutputStream to capture output and flush calls
        RecordingOutputStream recordingStream = new RecordingOutputStream();

        // Create the appender and wire everything together
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();
        appender.setEncoder(encoder);
        appender.setOutputStream(recordingStream);
        appender.setImmediateFlush(true);

        // Start the appender (calls encoder.init and encoder.start)
        appender.start();

        // Stub the encoder.doEncode to actually write to the recording stream
        Mockito.doAnswer(invocation -> {
            // write a known payload
            recordingStream.write("encoded".getBytes());
            return null;
        }).when(encoder).doEncode(Mockito.eq(event));

        // Act ----------------------------------------------------------------
        // invoke the protected append method (accessible because test is in same package)
        appender.append(event);

        // Assert ---------------------------------------------------------------
        // verify encoder was called exactly once with our event
        Mockito.verify(encoder, Mockito.times(1)).doEncode(event);
        // the payload written by the stub should be present
        assertEquals("encoded", recordingStream.getContent());
        // because immediateFlush is true, flush() must have been called
        assertTrue("OutputStream should have been flushed", recordingStream.isFlushed());
    }
}
