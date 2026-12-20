package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import java.io.OutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_writeByteArrayToOutputStreamWithPossibleFlush_11_STest {

    // expose the protected final method for testing
    private static class TestableOutputStreamAppender extends OutputStreamAppender<Object> {
        void invokeWriteByteArray(byte[] bytes) throws IOException {
            // the method we want to test is protected in the superclass
            super.writeByteArrayToOutputStreamWithPossibleFlush(bytes);
        }
    }

    @Test
    public void testWriteByteArrayToOutputStreamWithPossibleFlush() throws Exception {
        // arrange
        byte[] payload = "logback-test".getBytes(StandardCharsets.UTF_8);
        OutputStream mockOut = mock(OutputStream.class);
        TestableOutputStreamAppender appender = new TestableOutputStreamAppender();
        appender.setOutputStream(mockOut);

        // ---- case 1: immediateFlush = true ----
        appender.setImmediateFlush(true);
        appender.invokeWriteByteArray(payload);

        // assert that the bytes were written and flush was invoked
        verify(mockOut, times(1)).write(payload);
        verify(mockOut, times(1)).flush();

        // reset interactions for the next case
        reset(mockOut);

        // ---- case 2: immediateFlush = false ----
        appender.setImmediateFlush(false);
        appender.invokeWriteByteArray(payload);

        // assert that the bytes were written but flush was NOT invoked
        verify(mockOut, times(1)).write(payload);
        verify(mockOut, never()).flush();
    }
}
