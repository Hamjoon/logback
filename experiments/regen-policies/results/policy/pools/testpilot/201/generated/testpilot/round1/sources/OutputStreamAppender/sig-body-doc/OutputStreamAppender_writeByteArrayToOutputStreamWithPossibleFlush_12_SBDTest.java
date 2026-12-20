package ch.qos.logback.core;

import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_writeByteArrayToOutputStreamWithPossibleFlush_12_SBDTest {

    /**
     * Concrete subclass that exposes the protected method for testing.
     */
    private static class TestAppender extends OutputStreamAppender<DeferredProcessingAware> {
        void callWrite(byte[] bytes) throws IOException {
            writeByteArrayToOutputStreamWithPossibleFlush(bytes);
        }
    }

    @Test
    public void testWriteByteArrayToOutputStreamWithPossibleFlush() throws Exception {
        final byte[] payload = new byte[]{10, 20, 30};

        // -------------------------------------------------
        // Scenario 1: immediateFlush == true  → flush() must be called
        // -------------------------------------------------
        OutputStream mockOutFlush = mock(OutputStream.class);
        TestAppender appenderFlush = new TestAppender();
        appenderFlush.outputStream = mockOutFlush;   // protected field
        appenderFlush.immediateFlush = true;        // protected field

        appenderFlush.callWrite(payload);

        // verify that write(byte[]) was invoked with the exact payload
        verify(mockOutFlush, times(1)).write(eq(payload));
        // verify that flush() was invoked because immediateFlush is true
        verify(mockOutFlush, times(1)).flush();

        // -------------------------------------------------
        // Scenario 2: immediateFlush == false → flush() must NOT be called
        // -------------------------------------------------
        OutputStream mockOutNoFlush = mock(OutputStream.class);
        TestAppender appenderNoFlush = new TestAppender();
        appenderNoFlush.outputStream = mockOutNoFlush;
        appenderNoFlush.immediateFlush = false;

        appenderNoFlush.callWrite(payload);

        verify(mockOutNoFlush, times(1)).write(eq(payload));
        // flush must never be called when immediateFlush is false
        verify(mockOutNoFlush, never()).flush();
    }
}
