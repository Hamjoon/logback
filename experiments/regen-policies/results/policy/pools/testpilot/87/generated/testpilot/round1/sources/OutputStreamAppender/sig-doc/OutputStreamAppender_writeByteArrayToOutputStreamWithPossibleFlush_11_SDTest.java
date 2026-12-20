package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class OutputStreamAppender_writeByteArrayToOutputStreamWithPossibleFlush_11_SDTest {

    @Test
    public void testWriteByteArrayToOutputStreamWithPossibleFlush() throws IOException {
        // sample data to write
        final byte[] payload = "logback-test".getBytes(StandardCharsets.UTF_8);

        // -------------------------------------------------
        // 1) immediateFlush = true  →  write + flush
        // -------------------------------------------------
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        // make the mock behave like a normal stream (do nothing on write/flush)
        Mockito.doNothing().when(mockOut).write(Mockito.any(byte[].class));
        Mockito.doNothing().when(mockOut).flush();

        // create a concrete instance of the abstract appender
        OutputStreamAppender<Object> appender = new OutputStreamAppender<Object>() {
            @Override public void start() { /* no‑op for test */ }
        };
        // we are in the same package, so we can set the protected fields directly
        appender.outputStream = mockOut;
        appender.immediateFlush = true;

        // invoke the method under test
        appender.writeByteArrayToOutputStreamWithPossibleFlush(payload);

        // verify that write was called with the exact byte array and that flush was invoked
        Mockito.verify(mockOut).write(payload);
        Mockito.verify(mockOut).flush();

        // -------------------------------------------------
        // 2) immediateFlush = false → write only, no flush
        // -------------------------------------------------
        Mockito.reset(mockOut);
        Mockito.doNothing().when(mockOut).write(Mockito.any(byte[].class));
        Mockito.doNothing().when(mockOut).flush();

        appender.immediateFlush = false;
        appender.writeByteArrayToOutputStreamWithPossibleFlush(payload);

        // write must still happen
        Mockito.verify(mockOut).write(payload);
        // but flush must NOT be called
        Mockito.verify(mockOut, Mockito.never()).flush();
    }
}
