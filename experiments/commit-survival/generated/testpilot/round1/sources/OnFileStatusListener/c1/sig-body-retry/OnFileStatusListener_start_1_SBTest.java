package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class OnFileStatusListener_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // ---------- 1. Default filename (null) ----------
        // Spy the listener so we can verify protected addInfo() call
        OnFileStatusListener defaultListener = Mockito.spy(new OnFileStatusListener());

        // Ensure the internal filename field is null (it is by default)
        Field filenameField = OnFileStatusListener.class.getDeclaredField("filename");
        filenameField.setAccessible(true);
        filenameField.set(defaultListener, null);

        // Invoke start()
        defaultListener.start();

        // Verify that addInfo was called with the expected message
        ArgumentCaptor<String> infoCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(defaultListener).addInfo(infoCaptor.capture());
        assertThat(infoCaptor.getValue(),
                containsString("File option not set. Defaulting to \"status.txt\""));

        // Verify that the filename was defaulted to "status.txt"
        String actualFilename = (String) filenameField.get(defaultListener);
        assertEquals("status.txt", actualFilename);

        // Verify that the file was actually created in the current working directory
        File defaultFile = new File("status.txt");
        assertTrue("Default status file should exist after start()", defaultFile.exists());

        // Clean up the default file and stop the listener
        defaultListener.stop();
        assertTrue("Unable to delete default status file", defaultFile.delete());

        // ---------- 2. Explicit filename ----------
        // Create a temporary file path (delete the file so start() can create it)
        File temp = File.createTempFile("logback-status-", ".log");
        assertTrue(temp.delete()); // we only need the path, not the file itself

        OnFileStatusListener explicitListener = Mockito.spy(new OnFileStatusListener());

        // Set the filename via reflection (the public setter is not available in this version)
        filenameField.set(explicitListener, temp.getAbsolutePath());

        // Reset interactions before the second start
        Mockito.clearInvocations(explicitListener);

        // Invoke start()
        explicitListener.start();

        // No addInfo should be emitted for the explicit case
        Mockito.verify(explicitListener, Mockito.never()).addInfo(Mockito.anyString());

        // Verify that the internal filename matches the one we set
        String explicitFilename = (String) filenameField.get(explicitListener);
        assertEquals(temp.getAbsolutePath(), explicitFilename);

        // Verify that the file was created
        assertTrue("Explicit status file should exist after start()", temp.exists());

        // Clean up
        explicitListener.stop();
        assertTrue("Unable to delete explicit status file", temp.delete());
    }
}
