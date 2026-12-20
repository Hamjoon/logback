package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_setOutputStream_8_SBTest {

    // Simple OutputStream that records whether close() was invoked
    private static class TestOutputStream extends OutputStream {
        boolean closed = false;

        @Override
        public void write(int b) throws IOException {
            // no‑op
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }
    }

    @Test
    public void testSetOutputStream() throws Exception {
        // Mock encoder – we only care about the init(OutputStream) call
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);

        // Create the appender and wire the mock encoder
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();
        appender.setContext(new ContextBase());
        appender.setEncoder(mockEncoder);

        // First output stream (appender not started yet)
        TestOutputStream firstStream = new TestOutputStream();
        appender.setOutputStream(firstStream);

        // No init should have happened because the appender is not started
        verify(mockEncoder, never()).init(any(OutputStream.class));

        // Start the appender – this should trigger encoder.init for the already‑set stream
        appender.start();
        verify(mockEncoder, times(1)).init(firstStream);
        reset(mockEncoder); // reset interactions for the next phase

        // Second output stream – appender is already started
        TestOutputStream secondStream = new TestOutputStream();
        appender.setOutputStream(secondStream);

        // The first stream must have been closed
        assertTrue("First stream should be closed after setOutputStream", firstStream.closed);
        // The second stream must be the current one (indirectly verified by encoder.init argument)
        verify(mockEncoder, times(1)).init(secondStream);
        // No extra closes should have happened on the second stream yet
        assertFalse("Second stream should not be closed yet", secondStream.closed);
    }
}
