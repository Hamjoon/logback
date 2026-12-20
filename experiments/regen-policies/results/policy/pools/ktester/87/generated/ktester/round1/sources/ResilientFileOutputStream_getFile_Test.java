package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

class ResilientFileOutputStream_getFile_Test {

    private ResilientFileOutputStream resilientFileOutputStream;

    private File tempFile;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a temporary file that will be used for the test.
        // The file is created in the default temporary‑file directory and will be deleted after the test.
        tempFile = File.createTempFile("resilient-test-", ".log");
        // Ensure the file is deleted on JVM exit as a safety net.
        tempFile.deleteOnExit();
        // Instantiate the class under test.
        // Use append = false and a modest buffer size (e.g., 8192 bytes).
        resilientFileOutputStream = new ResilientFileOutputStream(tempFile, false, 8192);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Close the stream if it was opened.
        if (resilientFileOutputStream != null) {
            resilientFileOutputStream.close();
        }
        // Delete the temporary file created for the test.
        if (tempFile != null && tempFile.exists()) {
            boolean deleted = tempFile.delete();
            // The deletion is not critical for the test outcome, but we assert it for cleanliness.
            assertTrue(deleted, "Temporary file should be deleted in teardown");
        }
    }

    /**
     * Helper method that uses reflection to set the private {@code file} field
     * of a {@link ResilientFileOutputStream} instance.
     *
     * @param target the instance whose field should be modified
     * @param newFile the new {@link File} value (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static void setPrivateFileField(ResilientFileOutputStream target, File newFile) throws Exception {
        Field fileField = ResilientFileOutputStream.class.getDeclaredField("file");
        fileField.setAccessible(true);
        fileField.set(target, newFile);
    }

    @Test
    void getFile_returnsFileProvidedInConstructor() {
        // GIVEN – the set‑up in @BeforeEach has already created a ResilientFileOutputStream
        //       with 'tempFile' as the underlying file.
        // WHEN
        File returnedFile = resilientFileOutputStream.getFile();
        // THEN
        assertNotNull(returnedFile, "getFile() should never return null");
        assertEquals(tempFile, returnedFile, "getFile() must return the same File instance supplied to the constructor");
    }

    @Test
    void getFile_isConsistentAcrossMultipleCalls() {
        // GIVEN – already set up in @BeforeEach.
        // WHEN
        File firstCall = resilientFileOutputStream.getFile();
        File secondCall = resilientFileOutputStream.getFile();
        // THEN
        assertSame(firstCall, secondCall, "Multiple invocations of getFile() should return the same object reference");
    }

    /**
     * Simulate a situation where the internal {@code file} field is {@code null}
     * (the class does not expose a constructor that leaves it unset). The test
     * uses reflection to set the field to {@code null} and then asserts that
     * {@code getFile()} returns {@code null}.
     */
    @Test
    void getFile_returnsNullWhenFileFieldIsNull() throws Exception {
        // GIVEN – set the private 'file' field to null via reflection.
        setPrivateFileField(resilientFileOutputStream, null);
        // WHEN
        File result = resilientFileOutputStream.getFile();
        // THEN
        assertNull(result, "getFile() should return null when the internal file field is null");
    }

    /**
     * Verify that after reflectively changing the internal {@code file} field,
     * subsequent calls to {@code getFile()} return the newly set instance.
     */
    @Test
    void getFile_reflectivelyModified_returnsUpdatedFile() throws Exception {
        // GIVEN – a second temporary file to replace the original one.
        File anotherTempFile = File.createTempFile("resilient-test-other-", ".log");
        anotherTempFile.deleteOnExit();
        // Ensure the original file is currently set.
        assertEquals(tempFile, resilientFileOutputStream.getFile(), "Pre‑condition: the stream should initially hold the original tempFile");
        // WHEN – replace the private field via reflection.
        setPrivateFileField(resilientFileOutputStream, anotherTempFile);
        // THEN – getFile() should now return the new file instance.
        File returned = resilientFileOutputStream.getFile();
        assertEquals(anotherTempFile, returned, "After reflection, getFile() must return the newly assigned File instance");
        assertNotSame(tempFile, returned, "The returned File should not be the original instance after modification");
    }
}
