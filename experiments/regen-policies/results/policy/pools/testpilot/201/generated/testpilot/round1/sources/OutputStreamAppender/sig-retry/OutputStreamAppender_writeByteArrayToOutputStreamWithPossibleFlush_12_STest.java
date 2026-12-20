package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_writeByteArrayToOutputStreamWithPossibleFlush_12_STest {

    // A thin wrapper that makes the protected method accessible for testing
    static class TestableOutputStreamAppender extends OutputStreamAppender<Object> {

        // make the visibility match the superclass (public) and delegate to it
        @Override
        public void setOutputStream(OutputStream os) {
            super.setOutputStream(os);
        }

        // expose the package‑private method we want to test
        void callWrite(byte[] byteArray) throws IOException {
            super.writeByteArrayToOutputStreamWithPossibleFlush(byteArray);
        }
    }

    @Test
    public void testWriteByteArrayToOutputStreamWithPossibleFlush() throws Exception {
        byte[] payload = "logback-test".getBytes(StandardCharsets.UTF_8);

        // --------------------------------------------------------------------
        // Scenario 1: immediateFlush = true  →  write + flush should be invoked
        // --------------------------------------------------------------------
        TestableOutputStreamAppender appenderFlush = new TestableOutputStreamAppender();
        OutputStream mockOutFlush = mock(OutputStream.class);
        appenderFlush.setOutputStream(mockOutFlush);
        appenderFlush.setImmediateFlush(true);

        appenderFlush.callWrite(payload);

        // verify that the byte array was written exactly once
        verify(mockOutFlush, times(1)).write(eq(payload));
        // verify that a flush was performed
        verify(mockOutFlush, times(1)).flush();

        // --------------------------------------------------------------------
        // Scenario 2: immediateFlush = false →  write should be invoked, no flush
        // --------------------------------------------------------------------
        TestableOutputStreamAppender appenderNoFlush = new TestableOutputStreamAppender();
        OutputStream mockOutNoFlush = mock(OutputStream.class);
        appenderNoFlush.setOutputStream(mockOutNoFlush);
        appenderNoFlush.setImmediateFlush(false);

        appenderNoFlush.callWrite(payload);

        // verify that the byte array was written exactly once
        verify(mockOutNoFlush, times(1)).write(eq(payload));
        // verify that flush was never called
        verify(mockOutNoFlush, never()).flush();
    }
}
