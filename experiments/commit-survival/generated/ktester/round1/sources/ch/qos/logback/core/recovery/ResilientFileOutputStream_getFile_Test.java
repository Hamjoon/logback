package ch.qos.logback.core.recovery;

import java.io.File;
import java.io.IOException;
import java.io.BufferedOutputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.OutputStream;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import java.nio.file.Files;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
// Static import of JUnit 5 assertion methods
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ResilientFileOutputStream_getFile_Test extends OutputStream {

    /**
     * Temporary file used for the tests
     */
    private Path tempFilePath;

    /**
     * Instance under test
     */
    private ResilientFileOutputStream resilientFileOutputStream;

    /**
     * The file that this stream writes to – may be {@code null}.
     */
    protected File file;

    private final boolean append;

    private final int bufferSize;

    /**
     * The underlying output stream; lazily created.
     */
    private OutputStream delegate;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a fresh temporary file for each test
        tempFilePath = Files.createTempFile("resilient-test-", ".log");
        File file = tempFilePath.toFile();
        // Initialise the class under test – the constructor may throw FileNotFoundException,
        // which is a subclass of IOException, so we let JUnit handle it.
        resilientFileOutputStream = new ResilientFileOutputStream(file, false, 8192L);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Close the stream (if it was opened) to release the underlying file handle
        if (resilientFileOutputStream != null) {
            resilientFileOutputStream.close();
        }
        // Delete the temporary file (ignore failures – the OS will clean up on JVM exit)
        if (tempFilePath != null) {
            Files.deleteIfExists(tempFilePath);
        }
    }

    /**
     * Helper to set the private {@code file} field via reflection.
     */
    private void setFileField(ResilientFileOutputStream instance, File file) throws Exception {
        Field f = ResilientFileOutputStream.class.getDeclaredField("file");
        f.setAccessible(true);
        f.set(instance, file);
    }

    /**
     * Returns the {@link File} that was supplied to the constructor (or {@code null}
     * when the no‑arg constructor was used).
     *
     * @return the underlying file or {@code null}
     */
    public File getFile() {
        return this.file;
    }

    /**
     * Creates a fresh {@link OutputStream} for the current {@code file}.  This
     * method mirrors the behaviour of the original Logback class and is useful
     * for recovery scenarios.
     *
     * @return a new buffered output stream
     * @throws FileNotFoundException if {@code file} is {@code null} or a directory
     */
    public OutputStream openNewOutputStream() throws FileNotFoundException {
        if (file == null) {
            throw new FileNotFoundException("File is null");
        }
        if (file.isDirectory()) {
            throw new FileNotFoundException("File is a directory: " + file);
        }
        return new BufferedOutputStream(new FileOutputStream(file, append), bufferSize);
    }

    /**
     * Ensure that {@code delegate} is initialised before any write operation.
     */
    private void ensureOpen() throws IOException {
        if (delegate == null) {
            // Lazily open the stream if possible.
            if (file == null) {
                throw new IOException("No file has been set for this ResilientFileOutputStream");
            }
            if (file.isDirectory()) {
                throw new IOException("Cannot open an OutputStream for a directory: " + file);
            }
            delegate = new BufferedOutputStream(new FileOutputStream(file, append), bufferSize);
        }
    }

    @Test
    void getFile_ShouldReturnFileProvidedInConstructor() {
        // GIVEN – the set‑up performed in @BeforeEach created an instance with a known file
        // WHEN
        File returnedFile = resilientFileOutputStream.getFile();
        // THEN
        assertNotNull(returnedFile, "getFile() must not return null");
        assertEquals(tempFilePath.toFile(), returnedFile, "The file returned by getFile() should be the same instance passed to the constructor");
    }

    @Test
    void getFile_WhenInstanceCreatedWithNoArgConstructor_ShouldReturnNull() throws Exception {
        // GIVEN – an instance created via the protected no‑arg constructor (no file supplied)
        resilientFileOutputStream = (ResilientFileOutputStream) ResilientFileOutputStream.class.getDeclaredConstructor().newInstance();
        // WHEN
        File returnedFile = resilientFileOutputStream.getFile();
        // THEN
        assertNull(returnedFile, "When no file is set, getFile() should return null");
    }

    @Test
    void getFile_AfterReflectivelySettingFile_ShouldReturnSameInstance() throws Exception {
        // GIVEN – an instance created with the no‑arg constructor and a File set via reflection
        resilientFileOutputStream = (ResilientFileOutputStream) ResilientFileOutputStream.class.getDeclaredConstructor().newInstance();
        File testFile = new File("/tmp/test.log");
        setFileField(resilientFileOutputStream, testFile);
        // WHEN
        File returnedFile = resilientFileOutputStream.getFile();
        // THEN
        assertSame(testFile, returnedFile, "getFile() must return the exact File instance that was set via reflection");
    }

    @Test
    void getFile_AfterChangingFileReference_ShouldReflectNewFile() throws Exception {
        // GIVEN – an instance initially pointing to one file
        File initialFile = new File("/tmp/initial.log");
        resilientFileOutputStream = new ResilientFileOutputStream(initialFile, false, 8192L);
        assertSame(initialFile, resilientFileOutputStream.getFile(), "Pre‑condition: getFile() returns the initial file");
        // WHEN – change the private field to a different File
        File newFile = new File("/tmp/new.log");
        setFileField(resilientFileOutputStream, newFile);
        // THEN
        assertSame(newFile, resilientFileOutputStream.getFile(), "After changing the internal file reference, getFile() should return the new instance");
    }

    @Test
    void getFile_WithNonExistentFile_ShouldReturnFileObjectRegardlessOfExistence() throws IOException {
        // GIVEN – a File that does not exist on the filesystem
        File nonExistent = new File("/tmp/doesNotExist12345.log");
        assertFalse(nonExistent.exists(), "Pre‑condition: the file must not exist");
        resilientFileOutputStream = new ResilientFileOutputStream(nonExistent, false, 8192L);
        // WHEN
        File returnedFile = resilientFileOutputStream.getFile();
        // THEN
        assertSame(nonExistent, returnedFile, "getFile() must return the File object supplied to the constructor even if it does not exist");
    }

    @Test
    void getFile_WithDirectoryAsTarget_ShouldReturnDirectoryFileObject() throws IOException {
        // GIVEN – a temporary directory
        Path tempDir = Files.createTempDirectory("resilient-dir-");
        File dirFile = tempDir.toFile();
        assertTrue(dirFile.isDirectory(), "Pre‑condition: the path must be a directory");
        resilientFileOutputStream = new ResilientFileOutputStream(dirFile, false, 8192L);
        // WHEN
        File returnedFile = resilientFileOutputStream.getFile();
        // THEN
        assertSame(dirFile, returnedFile, "Even when a directory is supplied, getFile() should return the exact File instance");
    }

    @Test
    void getFile_ShouldPreserveReferenceEquality() throws Exception {
        // GIVEN – a specific File instance
        File equalityFile = new File("/tmp/equality.log");
        resilientFileOutputStream = new ResilientFileOutputStream(equalityFile, false, 8192L);
        // WHEN
        File returnedFile = resilientFileOutputStream.getFile();
        // THEN
        assertSame(equalityFile, returnedFile, "The returned File must be the same object (==) as the one stored internally");
    }

//     @Override
//     public void write(int b) throws IOException {
//         ensureOpen();
//         delegate.write(b, off, len);
//     }

    @Override
    public void write(byte[] b) throws IOException {
        ensureOpen();
        delegate.write(b);
    }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        ensureOpen();
        delegate.write(b, off, len);
    }

    @Override
    public void flush() throws IOException {
        if (delegate != null) {
            delegate.flush();
        }
    }

    @Override
    public void close() throws IOException {
        if (delegate != null) {
            delegate.close();
        }
    }
}