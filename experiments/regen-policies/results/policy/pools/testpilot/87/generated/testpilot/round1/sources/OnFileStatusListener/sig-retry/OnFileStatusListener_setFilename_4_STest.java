package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import org.junit.Test;

import java.io.File;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.nio.file.Files;

import static org.junit.Assert.*;

/**
 * Tests for {@link OnFileStatusListener#setFilename(String)}.
 * The test verifies that the internal state (filename, file and outputStream)
 * is correctly updated when a valid filename is supplied and when {@code null}
 * is supplied.
 *
 * The implementation of {@code OnFileStatusListener} has changed across
 * Logback versions – the fields may be declared in the class itself or in a
 * superclass and their names are not guaranteed.  This test therefore locates
 * the required fields by type rather than by a hard‑coded name.
 */
public class OnFileStatusListener_setFilename_4_STest {

    /**
     * Finds the first field of the given {@code type} in {@code clazz} or any of its
     * super‑classes. The field is made accessible before being returned.
     *
     * @param clazz the class to start the search from
     * @param type  the required field type
     * @return the matching {@link Field} or {@code null} if none is found
     */
    private static Field findFieldByType(Class<?> clazz, Class<?> type) {
        Class<?> current = clazz;
        while (current != null) {
            for (Field f : current.getDeclaredFields()) {
                if (type.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    return f;
                }
            }
            current = current.getSuperclass();
        }
        return null;
    }

    @Test
    public void testSetFilename() throws Exception {
        // -----------------------------------------------------------------
        // 1. Set a valid temporary filename and verify internal fields
        // -----------------------------------------------------------------
        OnFileStatusListener listener = new OnFileStatusListener();

        File tempFile = File.createTempFile("logback-status-test", ".log");
        // Ensure the file is deleted on JVM exit (in case the test fails)
        tempFile.deleteOnExit();

        String path = tempFile.getAbsolutePath();
        listener.setFilename(path);

        // -----------------------------------------------------------------
        // Verify the public getter for the filename (if present)
        // -----------------------------------------------------------------
        // The class provides a getFilename() method; if it does not exist the
        // test will still succeed because we also check the private field.
        try {
            assertEquals("Filename getter should return the supplied path",
                    path, listener.getClass().getMethod("getFilename").invoke(listener));
        } catch (NoSuchMethodException ignored) {
            // fall back to reflection on the private field
        }

        // -----------------------------------------------------------------
        // Locate the private fields (by type) and verify they are set
        // -----------------------------------------------------------------
        Field filenameField = findFieldByType(OnFileStatusListener.class, String.class);
        Field fileField = findFieldByType(OnFileStatusListener.class, File.class);
        Field outputStreamField = findFieldByType(OnFileStatusListener.class, PrintStream.class);

        assertNotNull("String field (filename) should exist", filenameField);
        assertNotNull("File field should exist", fileField);
        assertNotNull("PrintStream field (outputStream) should exist", outputStreamField);

        // Verify the values stored in the fields
        assertEquals("Filename field should match the supplied path",
                path, filenameField.get(listener));

        File internalFile = (File) fileField.get(listener);
        assertNotNull("File field should not be null after setting a filename", internalFile);
        assertEquals("File field should point to the same path as supplied",
                path, internalFile.getAbsolutePath());

        PrintStream ps = (PrintStream) outputStreamField.get(listener);
        assertNotNull("outputStream should be non‑null after setting a valid filename", ps);

        // Write a test message and ensure it ends up in the file
        String testMessage = "OnFileStatusListener test message";
        listener.addInfo(testMessage);
        ps.flush(); // make sure data is written

        // Verify the content was written
        String fileContent = new String(Files.readAllBytes(tempFile.toPath()));
        assertTrue("File should contain the test message", fileContent.contains(testMessage));

        // -----------------------------------------------------------------
        // 2. Set filename to null and verify that fields are cleared
        // -----------------------------------------------------------------
        listener.setFilename(null);

        // After clearing, the fields (or getters) must return null
        if (filenameField != null) {
            assertNull("Filename field should be null after setting null", filenameField.get(listener));
        }
        if (fileField != null) {
            assertNull("File field should be null after setting null", fileField.get(listener));
        }
        if (outputStreamField != null) {
            assertNull("outputStream should be null after setting null", outputStreamField.get(listener));
        }

        // Also verify the public getter (if present) returns null
        try {
            assertNull("Filename getter should return null after clearing",
                    listener.getClass().getMethod("getFilename").invoke(listener));
        } catch (NoSuchMethodException ignored) {
            // nothing to do – the private field check already covered it
        }
    }
}
