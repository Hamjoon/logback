package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;

public class OutputStreamAppender_writeByteArrayToOutputStreamWithPossibleFlush_11_SBDTest {

    /**
     * Subclass that makes the protected method {@code writeByteArrayToOutputStreamWithPossibleFlush}
     * visible for the test.
     */
    private static class TestAppender extends OutputStreamAppender<Object> {
        void callWrite(byte[] bytes) throws IOException {
            // invoke the protected method from the superclass
            super.writeByteArrayToOutputStreamWithPossibleFlush(bytes);
        }
    }

    @Test
    public void testWriteByteArrayToOutputStreamWithPossibleFlush() throws Exception {
        // sample payload
        byte[] payload = "logback-test".getBytes("UTF-8");

        // mock the OutputStream that the appender will write to
        OutputStream mockOut = Mockito.mock(OutputStream.class);

        // create the test appender and inject the mock OutputStream
        TestAppender appender = new TestAppender();
        appender.setOutputStream(mockOut); // OutputStreamAppender provides a public setter

        // -----------------------------------------------------------------
        // Scenario 1: immediateFlush = false  → only write() should be called
        // -----------------------------------------------------------------
        appender.immediateFlush = false; // protected field is directly accessible in subclass
        appender.callWrite(payload);

        // verify that write(byte[]) was invoked with the exact payload
        Mockito.verify(mockOut).write(payload);
        // verify that flush() was NOT invoked
        Mockito.verify(mockOut, Mockito.never()).flush();

        // reset interactions on the mock for the next scenario
        Mockito.reset(mockOut);

        // -----------------------------------------------------------------
        // Scenario 2: immediateFlush = true  → write() and flush() should be called
        // -----------------------------------------------------------------
        appender.immediateFlush = true;
        appender.callWrite(payload);

        // verify that write(byte[]) was invoked again
        Mockito.verify(mockOut).write(payload);
        // verify that flush() was invoked exactly once
        Mockito.verify(mockOut).flush();
    }
}
