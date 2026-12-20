package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.io.OutputStream;
import java.io.PrintStream;

/**
 * Tests for {@link OnFileStatusListener#start()}.
 */
public class OnFileStatusListener_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // 1. Create a temporary file that the listener will write to.
        File tempFile = File.createTempFile("logback-status-", ".log");
        tempFile.deleteOnExit();

        // 2. Instantiate the listener.
        OnFileStatusListener listener = new OnFileStatusListener();

        // 3. Configure the listener with the temporary file.
        //    The public API provides a setFile(String) method, but we fall back to reflection
        //    if the method is not present (different Logback versions).
        try {
            Method setFileMethod = listener.getClass().getMethod("setFile", String.class);
            setFileMethod.invoke(listener, tempFile.getAbsolutePath());
        } catch (NoSuchMethodException ignored) {
            // Older versions may store the filename in a private field called "filename".
            Field filenameField = listener.getClass().getDeclaredField("filename");
            filenameField.setAccessible(true);
            filenameField.set(listener, tempFile.getAbsolutePath());
        }

        // 4. Start the listener.
        listener.start();

        // 5. Verify that the listener reports being started.
        assertTrue("Listener should be started after start()", listener.isStarted());

        // 6. Verify that the underlying file has been created.
        assertTrue("The status file should exist after start()", tempFile.exists());

        // 7. Verify that the internal output stream (in the superclass) has been initialised.
        //    The field name may differ between Logback versions, so we locate it
        //    dynamically by looking for a field whose type is assignable to OutputStream or PrintStream.
        Class<?> clazz = listener.getClass();
        Field outputStreamField = null;
        while (clazz != null) {
            for (Field f : clazz.getDeclaredFields()) {
                if (OutputStream.class.isAssignableFrom(f.getType())
                        || PrintStream.class.isAssignableFrom(f.getType())) {
                    outputStreamField = f;
                    break;
                }
            }
            if (outputStreamField != null) {
                break;
            }
            clazz = clazz.getSuperclass();
        }

        assertNotNull("Could not locate the output stream field via reflection", outputStreamField);
        outputStreamField.setAccessible(true);
        Object outputStream = outputStreamField.get(listener);
        assertNotNull("The output stream should be non‑null after start()", outputStream);
    }
}
