package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_writeByteArrayToOutputStreamWithPossibleFlush_12_SDTest {

    /**
     * A minimal concrete implementation of {@link OutputStreamAppender} so that we can
     * instantiate it and invoke the protected {@code writeByteArrayToOutputStreamWithPossibleFlush}
     * method.
     */
    private static class TestAppender extends OutputStreamAppender<DeferredProcessingAware> {
        @Override
        public void start() { /* no‑op */ }

        @Override
        public void stop() { /* no‑op */ }

        @Override
        protected void append(DeferredProcessingAware eventObject) { /* no‑op */ }
    }

    @Test
    public void testWriteByteArrayToOutputStreamWithPossibleFlush() throws IOException {
        // Prepare a spy around a real ByteArrayOutputStream so we can verify write/flush calls.
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        OutputStream spyOut = Mockito.spy(realOut);

        // Create the appender and inject the spied output stream.
        TestAppender appender = new TestAppender();
        appender.setOutputStream(spyOut);

        // --------------------------------------------------------------------
        // Scenario 1: immediateFlush = true  →  flush() must be invoked.
        // --------------------------------------------------------------------
        appender.setImmediateFlush(true);
        byte[] payload1 = "first".getBytes("UTF-8");
        appender.writeByteArrayToOutputStreamWithPossibleFlush(payload1);

        // Verify that the byte array was written exactly once.
        verify(spyOut, times(1)).write(payload1);
        // Verify that flush was called exactly once.
        verify(spyOut, times(1)).flush();

        // Reset interactions before the next scenario.
        reset(spyOut);

        // --------------------------------------------------------------------
        // Scenario 2: immediateFlush = false  →  flush() must NOT be invoked.
        // --------------------------------------------------------------------
        appender.setImmediateFlush(false);
        byte[] payload2 = "second".getBytes("UTF-8");
        appender.writeByteArrayToOutputStreamWithPossibleFlush(payload2);

        // Verify that the byte array was written exactly once.
        verify(spyOut, times(1)).write(payload2);
        // Verify that flush was never called.
        verify(spyOut, never()).flush();

        // Additionally, ensure that the data actually made it into the underlying stream.
        // (Both payloads should be concatenated because we never reset the stream.)
        byte[] expected = new byte[payload1.length + payload2.length];
        System.arraycopy(payload1, 0, expected, 0, payload1.length);
        System.arraycopy(payload2, 0, expected, payload1.length, payload2.length);
        assertArrayEquals(expected, realOut.toByteArray());
    }
}
