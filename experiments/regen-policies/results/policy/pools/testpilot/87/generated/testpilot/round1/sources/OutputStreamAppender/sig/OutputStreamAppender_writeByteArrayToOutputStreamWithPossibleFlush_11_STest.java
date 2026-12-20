package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import java.io.IOException;
import java.io.OutputStream;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_writeByteArrayToOutputStreamWithPossibleFlush_11_STest {

    // Subclass that exposes the protected method for testing
    private static class TestAppender extends OutputStreamAppender<Object> {
        void invokeWriteByteArrayToOutputStreamWithPossibleFlush(byte[] bytes) throws IOException {
            writeByteArrayToOutputStreamWithPossibleFlush(bytes);
        }
    }

    @Test
    public void testWriteByteArrayToOutputStreamWithPossibleFlush() throws Exception {
        // Prepare a mock OutputStream
        OutputStream mockOut = mock(OutputStream.class);

        // Create the test appender and inject the mock OutputStream
        TestAppender appender = new TestAppender();
        appender.setOutputStream(mockOut);

        // -----------------------------------------------------------------
        // Scenario 1: immediateFlush = true (default). Expect write + flush.
        // -----------------------------------------------------------------
        appender.setImmediateFlush(true);
        byte[] data1 = new byte[] { 10, 20, 30 };
        appender.invokeWriteByteArrayToOutputStreamWithPossibleFlush(data1);

        // Verify that write(byte[]) was called with the exact array
        verify(mockOut, times(1)).write(data1);
        // Verify that flush() was called once
        verify(mockOut, times(1)).flush();

        // Reset interactions for the next scenario
        reset(mockOut);

        // -----------------------------------------------------------------
        // Scenario 2: immediateFlush = false. Expect write only, no flush.
        // -----------------------------------------------------------------
        appender.setImmediateFlush(false);
        byte[] data2 = new byte[] { 40, 50 };
        appender.invokeWriteByteArrayToOutputStreamWithPossibleFlush(data2);

        // Verify that write(byte[]) was called with the exact array
        verify(mockOut, times(1)).write(data2);
        // Verify that flush() was never called
        verify(mockOut, never()).flush();
    }
}
