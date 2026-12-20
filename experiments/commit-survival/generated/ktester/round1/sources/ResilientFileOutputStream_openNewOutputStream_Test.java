package ch.qos.logback.core.recovery;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ResilientFileOutputStream_openNewOutputStream_Test {

    private Path tempFilePath;
    private ResilientFileOutputStream resilientFileOutputStream;
    private SecurityManager originalSecurityManager;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a temporary file that will be used for each test
        tempFilePath = Files.createTempFile("rfos-test-", ".log");
        // Ensure the file is empty at start
        Files.write(tempFilePath, new byte[0]);
        // Instantiate the class under test.
        // Use append = false so that the constructor opens the file non‑append,
        // while openNewOutputStream() always opens it in append mode (true).
        resilientFileOutputStream = new ResilientFileOutputStream(
                tempFilePath.toFile(),
                false,
                8192);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the instance if it holds open resources
        if (resilientFileOutputStream != null) {
            try {
                // Attempt to invoke the protected close() method from the superclass
                var closeMethod = resilientFileOutputStream.getClass()
                        .getSuperclass()
                        .getDeclaredMethod("close");
                closeMethod.setAccessible(true);
                closeMethod.invoke(resilientFileOutputStream);
            } catch (NoSuchMethodException ignored) {
                // If the base class does not have a close method, nothing to do.
            }
        }
        // Delete the temporary file
        Files.deleteIfExists(tempFilePath);
    }

    private static File createReadOnlyFile() throws IOException {
        Path p = Files.createTempFile("rfos-readonly-", ".log");
        Files.write(p, "data".getBytes());
        File f = p.toFile();
        assertTrue(f.setWritable(false, false), "Make file read‑only");
        return f;
    }

    static Stream<Arguments> invalidFileProvider() throws Exception {
        return Stream.of(
                Arguments.of(Files.createTempDirectory("rfos-dir-").toFile(),
                        FileNotFoundException.class,
                        "Directory as target should cause FileNotFoundException"),
                Arguments.of(createReadOnlyFile(),
                        FileNotFoundException.class,
                        "Read‑only file should cause FileNotFoundException"),
                Arguments.of(null,
                        NullPointerException.class,
                        "Null file should cause NullPointerException"),
                Arguments.of(new File(Files.createTempDirectory("parent-dir-").toFile(),
                        "nonexistent/subdir/file.log"),
                        FileNotFoundException.class,
                        "Missing parent directories should cause FileNotFoundException")
        );
    }

    /**
     * Verify that {@code openNewOutputStream()} returns a {@link BufferedOutputStream}
     * and that data written to it is appended to the underlying file.
     */
    @Test
    void openNewOutputStream_returnsBufferedOutputStream_andAppendsData() throws Exception {
        // Invoke the package‑private method via reflection
        var m = ResilientFileOutputStream.class.getDeclaredMethod("openNewOutputStream");
        m.setAccessible(true);
        OutputStream os = (OutputStream) m.invoke(resilientFileOutputStream);
        // The returned stream should be a BufferedOutputStream
        assertTrue(os instanceof BufferedOutputStream,
                "openNewOutputStream should return a BufferedOutputStream");
        // Write some bytes
        byte[] data = "hello world".getBytes();
        os.write(data);
        os.flush();
        os.close();
        // Verify that the file now contains exactly the written bytes
        byte[] fileContent = Files.readAllBytes(tempFilePath);
        assertArrayEquals(data, fileContent,
                "File content should match the data written via the opened stream");
    }

    /**
     * Verify that the stream opened by {@code openNewOutputStream()} uses append mode.
     * Data written before invoking the method should remain and new data should be added.
     */
    @Test
    void openNewOutputStream_usesAppendMode() throws Exception {
        // Write initial content using a plain FileOutputStream (non‑append)
        byte[] initial = "first".getBytes();
        try (FileOutputStream fos = new FileOutputStream(tempFilePath.toFile(), false)) {
            fos.write(initial);
        }
        // Open a new output stream via the method under test
        var m = ResilientFileOutputStream.class.getDeclaredMethod("openNewOutputStream");
        m.setAccessible(true);
        OutputStream os = (OutputStream) m.invoke(resilientFileOutputStream);
        // Append additional content
        byte[] additional = "second".getBytes();
        os.write(additional);
        os.flush();
        os.close();
        // Expected file content is the concatenation of both writes
        byte[] expected = new byte[initial.length + additional.length];
        System.arraycopy(initial, 0, expected, 0, initial.length);
        System.arraycopy(additional, 0, expected, initial.length, additional.length);
        byte[] actual = Files.readAllBytes(tempFilePath);
        assertArrayEquals(expected, actual,
                "File content should contain the original data followed by the appended data");
    }

    /**
     * Normal behavior – the target file already exists and is writable.
     * The method should return a BufferedOutputStream that wraps a FileOutputStream
     * opened in append mode, and the private {@code fos} field must reference that
     * FileOutputStream instance.
     */
    @Test
    void openNewOutputStream_existingWritableFile_returnsBufferedAndSetsFos() throws Exception {
        // Ensure the file exists (it does already from @BeforeEach) and is writable
        assertTrue(Files.isWritable(tempFilePath));
        // Invoke the method
        var openMethod = ResilientFileOutputStream.class.getDeclaredMethod("openNewOutputStream");
        openMethod.setAccessible(true);
        OutputStream os = (OutputStream) openMethod.invoke(resilientFileOutputStream);
        assertTrue(os instanceof BufferedOutputStream,
                "Should be a BufferedOutputStream");
        // Access the private fos field
        var fosField = ResilientFileOutputStream.class.getDeclaredField("fos");
        fosField.setAccessible(true);
        Object fosObj = fosField.get(resilientFileOutputStream);
        assertNotNull(fosObj, "Private field 'fos' must be set");
        assertTrue(fosObj instanceof FileOutputStream,
                "'fos' should be a FileOutputStream");
        // Verify that the FileOutputStream has a valid FileDescriptor
        FileOutputStream fos = (FileOutputStream) fosObj;
        assertNotNull(fos.getFD(), "FileOutputStream should have a valid FileDescriptor");
        // Clean up
        os.close();
    }

    /**
     * Normal behavior – the target file does **not** exist before the call.
     * The method must create the file (append mode creates it automatically) and
     * return a BufferedOutputStream that writes to it.
     */
    @Test
    void openNewOutputStream_nonExistingFile_createsFileAndReturnsBuffered() throws Exception {
        // Delete the temporary file so that it does not exist
        Files.deleteIfExists(tempFilePath);
        assertFalse(Files.exists(tempFilePath));
        // Re‑instantiate the class with the now‑non‑existent file reference
        resilientFileOutputStream = new ResilientFileOutputStream(
                tempFilePath.toFile(),
                false,
                8192);
        // Invoke the method
        var openMethod = ResilientFileOutputStream.class.getDeclaredMethod("openNewOutputStream");
        openMethod.setAccessible(true);
        OutputStream os = (OutputStream) openMethod.invoke(resilientFileOutputStream);
        assertTrue(os instanceof BufferedOutputStream,
                "Should be a BufferedOutputStream");
        // Write something and verify the file is created with the data
        byte[] payload = "payload".getBytes();
        os.write(payload);
        os.flush();
        os.close();
        assertTrue(Files.exists(tempFilePath), "File should have been created");
        assertArrayEquals(payload, Files.readAllBytes(tempFilePath));
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("invalidFileProvider")
    void openNewOutputStream_invalidTargets_throwsExpectedException(File targetFile,
                                                                     Class<? extends Exception> expectedException,
                                                                     String description) throws Exception {
        // Prepare a ResilientFileOutputStream with the supplied target
        resilientFileOutputStream = new ResilientFileOutputStream(targetFile, false, 8192);
        var openMethod = ResilientFileOutputStream.class.getDeclaredMethod("openNewOutputStream");
        openMethod.setAccessible(true);
        Exception thrown = assertThrows(expectedException, () -> {
            try {
                openMethod.invoke(resilientFileOutputStream);
            } catch (java.lang.reflect.InvocationTargetException ite) {
                // unwrap the underlying cause
                throw ite.getCause();
            }
        }, description);
        // Verify the exact type (already done by assertThrows)
        assertEquals(expectedException, thrown.getClass());
    }

    @Test
    void openNewOutputStream_concurrentReopen_returnsNewInstancesAndUpdatesFos() throws Exception {
        var openMethod = ResilientFileOutputStream.class.getDeclaredMethod("openNewOutputStream");
        openMethod.setAccessible(true);
        var fosField = ResilientFileOutputStream.class.getDeclaredField("fos");
        fosField.setAccessible(true);
        // First call
        OutputStream first = (OutputStream) openMethod.invoke(resilientFileOutputStream);
        FileOutputStream fosFirst = (FileOutputStream) fosField.get(resilientFileOutputStream);
        assertNotNull(fosFirst, "fos should be set after first call");
        // Second call – the base class is expected to close the previous stream,
        // but we only verify that a *new* instance appears.
        OutputStream second = (OutputStream) openMethod.invoke(resilientFileOutputStream);
        FileOutputStream fosSecond = (FileOutputStream) fosField.get(resilientFileOutputStream);
        assertNotNull(fosSecond, "fos should be set after second call");
        // The two BufferedOutputStream objects must be distinct
        assertNotSame(first, second, "Each call should return a new BufferedOutputStream");
        // The underlying FileOutputStream instances must also be distinct
        assertNotSame(fosFirst, fosSecond, "fos should refer to the most recent FileOutputStream");
        // Clean up
        first.close();
        second.close();
    }

    @Test
    void openNewOutputStream_zeroLengthPath_throwsFileNotFoundException() throws Exception {
        File emptyPathFile = new File("");
        resilientFileOutputStream = new ResilientFileOutputStream(emptyPathFile, false, 8192);
        var openMethod = ResilientFileOutputStream.class.getDeclaredMethod("openNewOutputStream");
        openMethod.setAccessible(true);
        Exception thrown = assertThrows(FileNotFoundException.class, () -> {
            try {
                openMethod.invoke(resilientFileOutputStream);
            } catch (java.lang.reflect.InvocationTargetException ite) {
                throw ite.getCause();
            }
        }, "Empty file path should cause FileNotFoundException");
        assertTrue(thrown instanceof FileNotFoundException);
    }

    @Test
    void openNewOutputStream_securityManagerDeniesWrite_throwsSecurityException() throws Exception {
        // Install a SecurityManager that forbids writing to the temporary file
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkWrite(String file) {
                if (file != null && file.equals(tempFilePath.toString())) {
                    throw new SecurityException("Write access denied by test SecurityManager");
                }
                // otherwise allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }
        });
        var openMethod = ResilientFileOutputStream.class.getDeclaredMethod("openNewOutputStream");
        openMethod.setAccessible(true);
        Exception thrown = assertThrows(SecurityException.class, () -> {
            try {
                openMethod.invoke(resilientFileOutputStream);
            } catch (java.lang.reflect.InvocationTargetException ite) {
                throw ite.getCause();
            }
        }, "SecurityManager should block write and cause SecurityException");
        assertTrue(thrown.getMessage().contains("Write access denied"));
    }
}