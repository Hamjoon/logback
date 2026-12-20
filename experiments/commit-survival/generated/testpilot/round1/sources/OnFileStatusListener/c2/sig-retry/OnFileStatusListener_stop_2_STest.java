package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

/**
 * Test for {@link OnFileStatusListener#stop()}.
 */
public class OnFileStatusListener_stop_2_STest {

    @Test
    public void testStop() throws Exception {
        // Prepare a temporary file for the listener to use.
        File tempFile = File.createTempFile("logback-status", ".log");
        tempFile.deleteOnExit();

        // Create the listener.
        OnFileStatusListener listener = new OnFileStatusListener();

        // The current Logback version does not expose a public setFile(String) method.
        // Set the private "file" field via reflection instead.
        Field fileField = OnFileStatusListener.class.getDeclaredField("file");
        fileField.setAccessible(true);
        fileField.set(listener, tempFile.getAbsolutePath());

        // Start the listener – this should initialise the internal PrintWriter.
        listener.start();

        // Verify that the internal PrintWriter (named "pw") is non‑null after start().
        Field pwField = OnFileStatusListener.class.getDeclaredField("pw");
        pwField.setAccessible(true);
        Object pwBeforeStop = pwField.get(listener);
        assertNotNull("PrintWriter should be initialised after start()", pwBeforeStop);

        // Invoke stop() – the writer must be closed and the reference cleared.
        listener.stop();

        // After stop() the internal PrintWriter should be null.
        Object pwAfterStop = pwField.get(listener);
        assertNull("PrintWriter should be null after stop()", pwAfterStop);

        // Adding a status after stop() must not write anything to the file.
        InfoStatus status = new InfoStatus("message after stop", listener);
        listener.addStatusEvent(status);

        // Read the file content and assert it is empty.
        String fileContent = new String(Files.readAllBytes(tempFile.toPath()), StandardCharsets.UTF_8);
        assertThat("File must remain empty after stop() and subsequent status", fileContent,
                Matchers.isEmptyOrNullString());
    }
}
