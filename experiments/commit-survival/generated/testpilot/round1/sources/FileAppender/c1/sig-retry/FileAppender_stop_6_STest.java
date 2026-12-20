package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.IOException;

/**
 * Tests the {@code stop()} method of {@link FileAppender}.
 * The test verifies that the underlying {@link ResilientFileOutputStream}
 * is closed exactly once and that the appender reports it is no longer started.
 */
public class FileAppender_stop_6_STest {

    @Test
    public void testStop() throws Exception {
        // Create a mock ResilientFileOutputStream that we can verify interactions on.
        ResilientFileOutputStream mockStream = Mockito.mock(ResilientFileOutputStream.class);

        // Subclass FileAppender to inject the mock stream via openFile().
        FileAppender<Object> appender = new FileAppender<Object>() {
            @Override
            public ResilientFileOutputStream openFile(String fileName) throws IOException {
                // Return the mock instead of opening a real file.
                return mockStream;
            }
        };

        // Minimal configuration required for start().
        appender.setContext(new ContextBase());
        appender.setFile("dummy.log");   // the actual name is irrelevant because openFile is mocked.

        // Start the appender – this will invoke our overridden openFile() method.
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Invoke stop() – the method under test.
        appender.stop();

        // Verify that the mock stream's close() method was called exactly once.
        Mockito.verify(mockStream, Mockito.times(1)).close();

        // The appender should now report that it is stopped.
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }
}
