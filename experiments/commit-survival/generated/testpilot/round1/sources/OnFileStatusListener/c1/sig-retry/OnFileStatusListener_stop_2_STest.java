package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.PrintWriter;
import java.lang.reflect.Field;

/**
 * Tests for {@link OnFileStatusListener#stop()}.
 */
public class OnFileStatusListener_stop_2_STest {

    @Test
    public void testStop() throws Exception {
        // Create a temporary file for the listener to write to.
        File tempFile = File.createTempFile("OnFileStatusListenerTest", ".log");
        tempFile.deleteOnExit();

        // Initialise the listener with the temporary file.
        OnFileStatusListener listener = new OnFileStatusListener();
        // The correct setter name in Logback is setFile, not setFileName.
        listener.setFile(tempFile.getAbsolutePath());

        // Start the listener – this should create the internal PrintWriter.
        listener.start();

        // Access the private PrintWriter field (named "pw") via reflection.
        Field pwField = OnFileStatusListener.class.getDeclaredField("pw");
        pwField.setAccessible(true);
        PrintWriter pwBeforeStop = (PrintWriter) pwField.get(listener);
        assertNotNull("PrintWriter should be non‑null after start()", pwBeforeStop);
        assertFalse("PrintWriter should be open before stop()", pwBeforeStop.checkError());

        // Invoke stop() – the listener should close the writer and null the field.
        listener.stop();

        // After stop, the private PrintWriter field must be null.
        PrintWriter pwAfterStop = (PrintWriter) pwField.get(listener);
        assertNull("PrintWriter should be null after stop()", pwAfterStop);

        // Calling stop() a second time must be a no‑op and must not throw.
        listener.stop(); // should not throw any exception
    }
}
