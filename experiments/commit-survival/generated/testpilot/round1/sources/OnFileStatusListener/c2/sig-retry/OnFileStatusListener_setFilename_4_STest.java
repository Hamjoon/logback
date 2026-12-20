package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.Closeable;
import java.lang.reflect.Field;

/**
 * Tests for {@link OnFileStatusListener#setFilename(String)}.
 */
public class OnFileStatusListener_setFilename_4_STest {

    @Test
    public void testSetFilename() throws Exception {
        // Arrange: create a listener and a temporary file name
        OnFileStatusListener listener = new OnFileStatusListener();
        File tempFile = File.createTempFile("status", ".log");
        // we only need the name; the file will be recreated by the listener
        String filename = tempFile.getAbsolutePath();
        // delete the file now so the listener can create it afresh
        assertTrue("Unable to delete temporary file", tempFile.delete());

        // Act: set the filename
        listener.setFilename(filename);

        // Assert: the private field 'filename' must contain the value we set
        Field filenameField = OnFileStatusListener.class.getDeclaredField("filename");
        filenameField.setAccessible(true);
        String actualFilename = (String) filenameField.get(listener);
        assertEquals("Filename field was not updated correctly", filename, actualFilename);

        // Assert: the listener should have opened an output stream (private field 'outputStream')
        // The field is declared in the superclass (OnPrintStreamStatusListener), not directly in OnFileStatusListener.
        Class<?> superClass = OnFileStatusListener.class.getSuperclass();
        Field outField = superClass.getDeclaredField("outputStream");
        outField.setAccessible(true);
        Object outObj = outField.get(listener);
        assertNotNull("Output stream should have been created", outObj);
        assertTrue("Output stream should be Closeable", outObj instanceof Closeable);

        // Cleanup: close the stream and delete the file created by the listener
        ((Closeable) outObj).close();
        new File(filename).delete();
    }
}
