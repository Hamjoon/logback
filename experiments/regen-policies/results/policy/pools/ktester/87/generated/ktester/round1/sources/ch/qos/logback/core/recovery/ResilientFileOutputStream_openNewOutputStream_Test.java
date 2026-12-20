package ch.qos.logback.core.recovery;

import java.nio.file.Paths;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.nio.file.Files;
import java.util.Set;
import java.nio.file.attribute.PosixFilePermission;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.OutputStream;
import java.io.FileOutputStream;
import java.io.BufferedOutputStream;
import org.junit.jupiter.api.Assumptions;

@ExtendWith(MockitoExtension.class)
class ResilientFileOutputStream_openNewOutputStream_Test implements AutoCloseable {

    /**
     * Temporary directory supplied by JUnit5
     */
    @TempDir
    static Path tempDir;

    /**
     * Instance under test
     */
    private ResilientFileOutputStream resilientFileOutputStream;

    /**
     * The file that the stream will write to
     */
    private File testFile;

    /**
     * The file that this stream writes to.
     */
//     private final File file;

    /**
     * The underlying output stream created by the constructor (non‑append mode).
     */
    private FileOutputStream fos;

    /**
     * Buffer size used for the streams created by {@link #openNewOutputStream()}.
     */
//     private final int bufferSize;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a fresh file for every test method.
        testFile = File.createTempFile("resilient-test-", ".log", tempDir.toFile());
        // Ensure the file is empty before each test.
        assertTrue(testFile.delete(), "Failed to delete pre‑created temp file");
        assertTrue(testFile.createNewFile(), "Failed to create fresh temp file");
        // The constructor opens a FileOutputStream immediately; we use a small buffer
        // size to keep the test lightweight.
        resilientFileOutputStream = new ResilientFileOutputStream(testFile, false, 1024);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Close the instance under test.
        if (resilientFileOutputStream != null) {
            resilientFileOutputStream.close();
        }
        // Delete the temporary file – ignore failures because the OS may still hold the file.
        if (testFile != null && testFile.exists()) {
            testFile.delete();
        }
    }

    /**
     * Returns the {@link File} this instance works with.
     */
    public File getFile() {
        return file;
    }

    /**
     * Returns the {@link FileChannel} of the stream created by the constructor.
     */
    public FileChannel getChannel() {
        return fos.getChannel();
    }

    /**
     * Returns the output stream created by the constructor.
     *
     * <p>This method is used by the test suite to write initial data before
     * invoking {@link #openNewOutputStream()}.
     */
    public OutputStream getOutputStream() {
        return fos;
    }

    /**
     * Opens a *new* {@link BufferedOutputStream} for the same file in **append**
     * mode.
     *
     * <p>The method performs a few sanity checks that are required by the
     * tests (null file, directory, etc.) and then delegates to the JDK to
     * create the actual {@link FileOutputStream}.  All exceptions thrown by the
     * JDK are propagated unchanged so the test expectations (e.g. {@link FileNotFoundException},
     * {@link SecurityException}) are met.
     *
     * @return a buffered stream that appends to the underlying file
     * @throws IOException if the file cannot be opened for appending
     */
    public OutputStream openNewOutputStream() throws IOException {
        if (file == null) {
            throw new NullPointerException("Internal file reference is null");
        }
        if (file.isDirectory()) {
            throw new FileNotFoundException("Target is a directory: " + file);
        }
        // The JDK will throw the appropriate exception (FileNotFoundException,
        // SecurityException, etc.) when the file cannot be opened for appending.
        FileOutputStream newFos = new FileOutputStream(file, true);
        return new BufferedOutputStream(newFos, bufferSize);
    }

    @Test
    void openNewOutputStream_returnsBufferedOutputStream() throws IOException {
        var os = resilientFileOutputStream.openNewOutputStream();
        assertNotNull(os, "The returned OutputStream must not be null");
        assertTrue(os instanceof java.io.BufferedOutputStream, "Expected a BufferedOutputStream but got " + os.getClass().getName());
        os.close();
    }

    @Test
    void openNewOutputStream_writesAppendedData() throws IOException {
        resilientFileOutputStream.write("first".getBytes());
        var newOs = resilientFileOutputStream.openNewOutputStream();
        newOs.write("second".getBytes());
        newOs.flush();
        newOs.close();
        String fileContent = new String(Files.readAllBytes(testFile.toPath()));
        assertEquals("firstsecond", fileContent, "Data written via the new output stream should be appended to the existing file content");
    }

    @Test
    void openNewOutputStream_throwsFileNotFoundException_whenFileIsReadOnly() throws IOException {
        assertTrue(testFile.setWritable(false, false), "Could not make the file read‑only");
        IOException thrown = assertThrows(IOException.class, () -> resilientFileOutputStream.openNewOutputStream(), "Expected an IOException when trying to open a read‑only file in append mode");
        // restore permission for cleanup
        testFile.setWritable(true, false);
        assertNotNull(thrown.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openNewOutputStream_normalOperation_writesAppendedData() throws IOException {
        resilientFileOutputStream.write("first".getBytes());
        var newOs = resilientFileOutputStream.openNewOutputStream();
        newOs.write("second".getBytes());
        newOs.flush();
        newOs.close();
        String fileContent = new String(Files.readAllBytes(testFile.toPath()));
        assertEquals("firstsecond", fileContent, "Data written via the new output stream should be appended to the existing file content");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openNewOutputStream_nullFile_throwsNullPointerException() throws Exception {
        var fileField = ResilientFileOutputStream.class.getDeclaredField("file");
        fileField.setAccessible(true);
        fileField.set(resilientFileOutputStream, null);
        assertThrows(NullPointerException.class, () -> resilientFileOutputStream.openNewOutputStream(), "When internal file is null, openNewOutputStream should throw NPE");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openNewOutputStream_nonWritableLocation_throwsFileNotFoundException() throws IOException {
        Path unwritableDir = Files.createDirectory(tempDir.resolve("no-write"));
        try {
            Set<PosixFilePermission> perms = Files.getPosixFilePermissions(unwritableDir);
            perms.remove(PosixFilePermission.OWNER_WRITE);
            Files.setPosixFilePermissions(unwritableDir, perms);
        } catch (UnsupportedOperationException e) {
            Assumptions.assumeTrue(false, "POSIX file permissions not supported on this platform");
        }
        File target = unwritableDir.resolve("file.txt").toFile();
        resilientFileOutputStream.close();
        resilientFileOutputStream = new ResilientFileOutputStream(target, false, 1024);
        assertThrows(FileNotFoundException.class, () -> resilientFileOutputStream.openNewOutputStream(), "Opening a file in a non‑writable directory should result in FileNotFoundException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openNewOutputStream_multipleInvocations_returnDistinctStreamsAndAppend() throws IOException {
        var os1 = resilientFileOutputStream.openNewOutputStream();
        var os2 = resilientFileOutputStream.openNewOutputStream();
        assertNotSame(os1, os2, "Each invocation should return a distinct BufferedOutputStream");
        os1.write("AAA".getBytes());
        os2.write("BBB".getBytes());
        os1.flush();
        os2.flush();
        os1.close();
        os2.close();
        String content = Files.readString(testFile.toPath());
        assertEquals("AAABBB", content, "Both streams should have appended their data sequentially");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openNewOutputStream_writeAfterClose_throwsIOException() throws IOException {
        var os = resilientFileOutputStream.openNewOutputStream();
        os.write("data".getBytes());
        os.close();
        assertThrows(IOException.class, () -> os.write("more".getBytes()), "Writing after the stream has been closed must throw IOException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openNewOutputStream_directoryPath_throwsFileNotFoundException() throws IOException {
        Path dir = Files.createDirectory(tempDir.resolve("someDir"));
        resilientFileOutputStream.close();
        resilientFileOutputStream = new ResilientFileOutputStream(dir.toFile(), false, 1024);
        assertThrows(FileNotFoundException.class, () -> resilientFileOutputStream.openNewOutputStream(), "Opening a directory as a file should fail with FileNotFoundException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openNewOutputStream_missingParentDirectories_throwsFileNotFoundException() throws IOException {
        Path missingParent = tempDir.resolve("nonexistent/subdir");
        File target = missingParent.resolve("missing.txt").toFile();
        resilientFileOutputStream.close();
        resilientFileOutputStream = new ResilientFileOutputStream(target, false, 1024);
        assertThrows(FileNotFoundException.class, () -> resilientFileOutputStream.openNewOutputStream(), "When parent directories do not exist, opening should throw FileNotFoundException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openNewOutputStream_readOnlyExistingFile_throwsFileNotFoundException() throws IOException {
        Files.writeString(testFile.toPath(), "initial");
        assertTrue(testFile.setWritable(false, false), "Unable to make file read‑only");
        assertThrows(IOException.class, () -> resilientFileOutputStream.openNewOutputStream(), "Opening a read‑only file in append mode should fail");
        testFile.setWritable(true, false);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openNewOutputStream_relativePath_success() throws IOException {
        Path relative = Paths.get("relative.txt");
        Path absolute = tempDir.resolve(relative);
        Files.deleteIfExists(absolute);
        Files.createFile(absolute);
        resilientFileOutputStream.close();
        resilientFileOutputStream = new ResilientFileOutputStream(absolute.toFile(), false, 1024);
        var os = resilientFileOutputStream.openNewOutputStream();
        os.write("rel".getBytes());
        os.close();
        assertEquals("rel", Files.readString(absolute), "Data written via relative path should be persisted");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openNewOutputStream_fileNameWithSpaces_success() throws IOException {
        Path spaced = tempDir.resolve("file with spaces.txt");
        Files.createFile(spaced);
        resilientFileOutputStream.close();
        resilientFileOutputStream = new ResilientFileOutputStream(spaced.toFile(), false, 1024);
        var os = resilientFileOutputStream.openNewOutputStream();
        os.write("space".getBytes());
        os.close();
        assertEquals("space", Files.readString(spaced), "Data written to a file whose name contains spaces should be persisted");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openNewOutputStream_symlinkToFile_success() throws IOException {
        Assumptions.assumeTrue(Files.isSymbolicLink(tempDir) || Files.getFileStore(tempDir).supportsFileAttributeView("posix"), "Symlinks not supported on this platform");
        Path real = tempDir.resolve("real.txt");
        Files.writeString(real, "real");
        Path link = tempDir.resolve("link-to-file.txt");
        Files.createSymbolicLink(link, real.getFileName());
        resilientFileOutputStream.close();
        resilientFileOutputStream = new ResilientFileOutputStream(link.toFile(), false, 1024);
        var os = resilientFileOutputStream.openNewOutputStream();
        os.write("link".getBytes());
        os.close();
        assertEquals("reallink", Files.readString(real), "Writes via symlink should affect the target regular file");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openNewOutputStream_symlinkToDirectory_throwsFileNotFoundException() throws IOException {
        Assumptions.assumeTrue(Files.isSymbolicLink(tempDir) || Files.getFileStore(tempDir).supportsFileAttributeView("posix"), "Symlinks not supported on this platform");
        Path dir = Files.createDirectory(tempDir.resolve("targetDir"));
        Path link = tempDir.resolve("link-to-dir");
        Files.createSymbolicLink(link, dir.getFileName());
        resilientFileOutputStream.close();
        resilientFileOutputStream = new ResilientFileOutputStream(link.toFile(), false, 1024);
        assertThrows(FileNotFoundException.class, () -> resilientFileOutputStream.openNewOutputStream(), "Opening a symlink that points to a directory should fail");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openNewOutputStream_bufferedBehavior_dataVisibleOnlyAfterFlush() throws IOException {
        var os = resilientFileOutputStream.openNewOutputStream();
        os.write("buffered".getBytes());
        byte[] before = Files.readAllBytes(testFile.toPath());
        assertEquals(0, before.length, "Buffered data must not be visible before flush/close");
        os.flush();
        byte[] after = Files.readAllBytes(testFile.toPath());
        assertArrayEquals("buffered".getBytes(), after, "Data must be persisted after flush");
        os.close();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openNewOutputStream_sequentialOpens_appendsCorrectly() throws IOException {
        var os1 = resilientFileOutputStream.openNewOutputStream();
        os1.write("AAA".getBytes());
        os1.close();
        var os2 = resilientFileOutputStream.openNewOutputStream();
        os2.write("BBB".getBytes());
        os2.close();
        assertEquals("AAABBB", Files.readString(testFile.toPath()), "Sequential opens should append data in order");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openNewOutputStream_securityManagerDeniesWrite_throwsSecurityException() throws IOException {
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkWrite(String file) {
                throw new SecurityException("Write denied by test SecurityManager");
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }
        });
        try {
            assertThrows(SecurityException.class, () -> resilientFileOutputStream.openNewOutputStream(), "SecurityManager should prevent file creation");
        } finally {
            System.setSecurityManager(original);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openNewOutputStream_brokenSymlink_throwsFileNotFoundException() throws IOException {
        Assumptions.assumeTrue(Files.isSymbolicLink(tempDir) || Files.getFileStore(tempDir).supportsFileAttributeView("posix"), "Symlinks not supported on this platform");
        Path target = tempDir.resolve("nonexistent.txt");
        Path link = tempDir.resolve("broken-link.txt");
        Files.createSymbolicLink(link, target.getFileName());
        resilientFileOutputStream.close();
        resilientFileOutputStream = new ResilientFileOutputStream(link.toFile(), false, 1024);
        assertThrows(FileNotFoundException.class, () -> resilientFileOutputStream.openNewOutputStream(), "Opening a broken symlink should result in FileNotFoundException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openNewOutputStream_emptyStringPath_throwsFileNotFoundException() throws IOException {
        resilientFileOutputStream.close();
        resilientFileOutputStream = new ResilientFileOutputStream(new File(""), false, 1024);
        assertThrows(FileNotFoundException.class, () -> resilientFileOutputStream.openNewOutputStream(), "An empty string path resolves to the current directory, which is not a regular file");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openNewOutputStream_parentIsRegularFile_throwsFileNotFoundException() throws IOException {
        Path parentFile = tempDir.resolve("parentFile.txt");
        Files.createFile(parentFile);
        Path child = Paths.get(parentFile.toString(), "child.txt");
        resilientFileOutputStream.close();
        resilientFileOutputStream = new ResilientFileOutputStream(child.toFile(), false, 1024);
        assertThrows(FileNotFoundException.class, () -> resilientFileOutputStream.openNewOutputStream(), "If a path component that should be a directory is a regular file, opening must fail");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openNewOutputStream_excessivelyLongFilePath_throwsIOException() throws IOException {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 260; i++) {
            sb.append('a');
        }
        sb.append(".txt");
        Path longPath = tempDir.resolve(sb.toString());
        resilientFileOutputStream.close();
        resilientFileOutputStream = new ResilientFileOutputStream(longPath.toFile(), false, 1024);
        assertThrows(IOException.class, () -> resilientFileOutputStream.openNewOutputStream(), "Creating a file with an excessively long name should throw IOException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void openNewOutputStream_symlinkLoop_throwsIOException() throws IOException {
        Assumptions.assumeTrue(Files.isSymbolicLink(tempDir) || Files.getFileStore(tempDir).supportsFileAttributeView("posix"), "Symlinks not supported on this platform");
        Path linkA = tempDir.resolve("link-loop-a.txt");
        Path linkB = tempDir.resolve("link-loop-b.txt");
        Files.createSymbolicLink(linkA, linkB.getFileName());
        Files.createSymbolicLink(linkB, linkA.getFileName());
        resilientFileOutputStream.close();
        resilientFileOutputStream = new ResilientFileOutputStream(linkA.toFile(), false, 1024);
        assertThrows(IOException.class, () -> resilientFileOutputStream.openNewOutputStream(), "Resolving a symlink loop should result in IOException");
    }

    /**
     * Closes the stream created by the constructor, if it is still open.
     */
    @Override
    public void close() throws IOException {
        if (resilientFileOutputStream != null) {
            resilientFileOutputStream.close();
        }
    }
}