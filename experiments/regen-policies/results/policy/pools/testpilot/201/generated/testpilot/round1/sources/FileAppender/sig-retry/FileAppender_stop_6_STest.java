package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.encoder.EchoEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.lang.reflect.Field;

/**
 * Tests the {@link FileAppender#stop()} method.
 */
public class FileAppender_stop_6_STest {

    @Test
    public void testStop() throws Exception {
        // Create a temporary file that the appender will write to.
        File temp = File.createTempFile("logback-test", ".log");
        temp.deleteOnExit();

        // Set up the FileAppender.
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());
        appender.setFile(temp.getAbsolutePath());

        // FileAppender needs an encoder to start successfully.
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        encoder.setContext(appender.getContext());
        encoder.start();
        appender.setEncoder(encoder);

        // Start the appender – this should create the ResilientFileOutputStream.
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        // Use reflection to obtain the private 'outputStream' field.
        Field outputStreamField = FileAppender.class.getDeclaredField("outputStream");
        outputStreamField.setAccessible(true);
        Object outputStreamBeforeStop = outputStreamField.get(appender);
        assertNotNull("outputStream must be non‑null after start()", outputStreamBeforeStop);

        // Call stop().
        appender.stop();

        // After stop() the outputStream field must be cleared (set to null).
        Object outputStreamAfterStop = outputStreamField.get(appender);
        assertNull("outputStream must be null after stop()", outputStreamAfterStop);

        // The 'file' field should also be cleared.
        Field fileField = FileAppender.class.getDeclaredField("file");
        fileField.setAccessible(true);
        Object fileAfterStop = fileField.get(appender);
        assertNull("file must be null after stop()", fileAfterStop);

        // The underlying file should still exist – stop() does not delete it.
        assertTrue("Log file should still exist after stop()", temp.exists());
    }
}
