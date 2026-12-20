package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import static org.mockito.Mockito.*;

/**
 * Tests the protected method
 * {@link OutputStreamAppender#writeByteArrayToOutputStreamWithPossibleFlush(byte[])}.
 *
 * The test verifies that the byte array is written to the underlying
 * {@link OutputStream} and that a flush is performed only when the
 * {@code immediateFlush} flag is {@code true}.
 */
public class OutputStreamAppender_writeByteArrayToOutputStreamWithPossibleFlush_11_SBTest {

    /**
     * A concrete subclass that exposes the protected method and the
     * {@code immediateFlush} and {@code outputStream} fields for test
     * manipulation.
     */
    private static class TestAppender extends OutputStreamAppender<Object> {
        void callWriteByteArrayToOutputStreamWithPossibleFlush(byte[] bytes) throws IOException {
            writeByteArrayToOutputStreamWithPossibleFlush(bytes);
        }

        void setImmediateFlush(boolean flag) {
            this.immediateFlush = flag;
        }

        void setOutputStream(OutputStream os) {
            this.outputStream = os;
        }
    }

    @Test
    public void testWriteByteArrayToOutputStreamWithPossibleFlush() throws Exception {
        // Sample data to be written
        byte[] payload = "logback-test".getBytes(StandardCharsets.UTF_8);

        // -----------------------------------------------------------------
        // Scenario 1: immediateFlush == true  → write + flush
        // -----------------------------------------------------------------
        OutputStream mockOutFlush = Mockito.mock(OutputStream.class);
        TestAppender appenderFlush = new TestAppender();
        appenderFlush.setOutputStream(mockOutFlush);
        appenderFlush.setImmediateFlush(true);

        appenderFlush.callWriteByteArrayToOutputStreamWithPossibleFlush(payload);

        // verify that write(byte[]) was called with the exact payload
        verify(mockOutFlush, times(1)).write(payload);
        // verify that flush() was called because immediateFlush is true
        verify(mockOutFlush, times(1)).flush();

        // -----------------------------------------------------------------
        // Scenario 2: immediateFlush == false → write only, no flush
        // -----------------------------------------------------------------
        OutputStream mockOutNoFlush = Mockito.mock(OutputStream.class);
        TestAppender appenderNoFlush = new TestAppender();
        appenderNoFlush.setOutputStream(mockOutNoFlush);
        appenderNoFlush.setImmediateFlush(false);

        appenderNoFlush.callWriteByteArrayToOutputStreamWithPossibleFlush(payload);

        // write must still happen
        verify(mockOutNoFlush, times(1)).write(payload);
        // flush must NOT be invoked
        verify(mockOutNoFlush, never()).flush();
    }
}
