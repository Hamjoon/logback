package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.util.ContextBase;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;

/**
 * Tests the {@link FileAppender#start()} method.
 */
public class FileAppender_start_5_STest {

    @Test
    public void testStart() throws IOException {
        // Prepare a temporary file for the appender to write to.
        File tempFile = File.createTempFile("logback-test", ".log");
        tempFile.deleteOnExit();

        // Create the appender and configure the minimal required properties.
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());
        appender.setFile(tempFile.getAbsolutePath());

        // Mock an Encoder – we only need to verify that its start() method is invoked.
        @SuppressWarnings("unchecked")
        Encoder<Object> encoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        appender.setEncoder(encoder);

        // Invoke the method under test.
        appender.start();

        // Verify that the appender reports being started.
        assertTrue("Appender should be started", appender.isStarted());

        // Verify that the encoder's start() method was called exactly once.
        Mockito.verify(encoder, Mockito.times(1)).start();

        // Verify that the output stream created by start() is a ResilientFileOutputStream.
        assertThat("OutputStream should be a ResilientFileOutputStream",
                appender.getOutputStream(), Matchers.instanceOf(ResilientFileOutputStream.class));

        // Clean up.
        appender.stop();
        // The temporary file is deleted on JVM exit; explicit deletion is optional.
    }
}
