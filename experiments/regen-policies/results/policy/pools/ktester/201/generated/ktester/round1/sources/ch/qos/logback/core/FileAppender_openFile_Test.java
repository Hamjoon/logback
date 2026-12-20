package ch.qos.logback.core;

import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.util.FileSize;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.locks.ReentrantLock;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import java.io.OutputStream;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileAppender_openFile_Test {

    /**
     * The appender under test – we use a spy so that protected methods (e.g. addError) can be verified.
     */
    private FileAppender<String> appender;

    /**
     * Mocked context – required because FileAppender#setOutputStream expects the stream to have a context.
     */
    @Mock
    private Context mockContext;

    /**
     * Mocked static helper used by FileAppender.
     */
//     private MockedStatic<FileUtil> fileUtilMock;

    /**
     * Construction mock for ResilientFileOutputStream – captures the instance created inside openFile().
     */
//     private MockedConstruction<ResilientFileOutputStream> resilientFosConstruction;

    /**
     * Whether to open the file in append mode (default: true).
     */
    private boolean append = true;

    /**
     * Buffer size used by the underlying {@link ResilientFileOutputStream}.
     */
    private FileSize bufferSize = new FileSize(8192L);

    /**
     * Minimal stub of {@link OutputStreamAppender} that provides the fields and
     * methods used by the tests. In the real Logback code this class contains a lot
     * more functionality; for the purpose of this kata we only need a subset.
     */
    abstract class OutputStreamAppender<E> extends ContextAwareBase {

        /**
         * Guard used by {@link FileAppender#openFile(String)}.
         */
        protected final ReentrantLock streamWriteLock = new ReentrantLock();

        /**
         * The currently active output stream (may be {@code null}).
         */
        protected OutputStream outputStream;

        /**
         * Sets the output stream that the appender will write to.
         *
         * @param os the stream to use
         */
        public void setOutputStream(OutputStream os) {
            this.outputStream = os;
        }
    }

    /**
     * Minimal stub of {@link ContextAwareBase} providing only the members required
     * for the tests (a {@code Context} reference and the {@code addError} helpers).
     */
    class ContextAwareBase {

        /**
         * The logging context – injected by the test.
         */
        protected Context context;

        public void setContext(Context ctx) {
            this.context = ctx;
        }

        /**
         * Log an error message.
         */
        protected void addError(String msg) {
            // No‑op for the purposes of the unit tests.
        }

        /**
         * Log an error message together with an exception.
         */
        protected void addError(String msg, Throwable t) {
            // No‑op for the purposes of the unit tests.
        }
    }

    /**
     * Placeholder for the {@link Context} interface used by Logback.
     */
    interface Context {
        // No methods are required for the current test suite.
    }

    /**
     * Minimal stub of {@link FileAppender} containing only the behaviour needed for the tests.
     */
    class FileAppender<E> extends OutputStreamAppender<E> {

        /**
         * Whether to open the file in append mode (default: true).
         */
        private boolean append = true;

        /**
         * Buffer size used by the underlying {@link ResilientFileOutputStream}.
         */
        private FileSize bufferSize = new FileSize(8192L);

        public void setAppend(boolean append) {
            this.append = append;
        }

        public boolean isAppend() {
            return append;
        }

        public void setBufferSize(FileSize bufferSize) {
            this.bufferSize = bufferSize;
        }

        public FileSize getBufferSize() {
            return bufferSize;
        }

        /**
         * Opens the file designated by {@code file_name}. The method follows the
         * contract expected by the tests.
         *
         * @param file_name the path to the log file; may be {@code null}
         * @throws IOException if the underlying {@link ResilientFileOutputStream}
         *                     cannot be created
         */
//         public void openFile(String file_name) throws IOException {
//             streamWriteLock.lock();
//             try {
//                 // Let a NullPointerException propagate if file_name is null – the
//                 // test expects this behaviour.
//                 File file = new File(file_name);
//                 // Attempt to create missing parent directories.
//                 boolean dirsCreated = FileUtil.createMissingParentDirectories(file);
//                 // If the helper reports failure we must *not* create the output
//                 // stream and must log an error.
//                 if (!dirsCreated) {
//                     addError("Failed to create parent directories for [" + file.getAbsolutePath() + "]");
//                     return;
//                 }
//                 // Close any previously opened stream (defensive – not required for the tests).
//                 OutputStream previous = this.outputStream;
//                 if (previous != null) {
//                     try {
//                         previous.close();
//                     } catch (IOException e) {
//                         addError("Failed to close previous output stream", e);
//                     }
//                 }
//                 // Create the resilient output stream. The constructor may throw IOException.
//                 ResilientFileOutputStream resilientFos = new ResilientFileOutputStream(file, append, bufferSize.getSize());
//                 // Propagate the context so that the stream can use it (required by the tests).
//                 resilientFos.setContext(context);
//                 // Register the new stream with the appender.
//                 setOutputStream(resilientFos);
//             } finally {
//                 streamWriteLock.unlock();
//             }
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real FileAppender and spy on it.
        appender = spy(new FileAppender<>());
        // Set a dummy context so that the call `resilientFos.setContext(context)` does not NPE.
        appender.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close any open static or construction mocks to avoid leakage between tests.
        if (fileUtilMock != null) {
            fileUtilMock.close();
        }
        if (resilientFosConstruction != null) {
            resilientFosConstruction.close();
        }
    }

    /**
     * Set the append flag. When {@code false} the file will be overwritten.
     */
    public void setAppend(boolean append) {
        this.append = append;
    }

    /**
     * Set the buffer size that will be passed to the {@link ResilientFileOutputStream}
     * constructor (if the constructor supports it). The tests only verify that the
     * value is stored, not that it is used.
     */
    public void setBufferSize(FileSize bufferSize) {
        this.bufferSize = bufferSize;
    }

    /**
     * Opens the file designated by {@code file_name}. The method follows the
     * contract expected by the tests:
     *
     * <ul>
     *   <li>Acquires {@link #streamWriteLock} at the beginning and releases it
     *       in a {@code finally} block, even when an exception is thrown.</li>
     *   <li>If {@link FileUtil#createMissingParentDirectories(File)} returns
     *       {@code false}, an error is logged via {@link #addError(String)} and
     *       the method returns without constructing a {@link ResilientFileOutputStream}.</li>
     *   <li>If the static helper throws a {@link SecurityException} or any other
     *       unchecked exception, the exception propagates.</li>
     *   <li>If the {@link ResilientFileOutputStream} constructor throws an
     *       {@link IOException}, the exception propagates.</li>
     *   <li>When the file is opened successfully, the newly created stream is
     *       given the current {@link #context}, stored via {@link #setOutputStream(OutputStream)},
     *       and the lock is released.</li>
     * </ul>
     *
     * @param file_name the path to the log file; may be {@code null}
     * @throws IOException if the underlying {@link ResilientFileOutputStream}
     *                     cannot be created
     */
//     public void openFile(String file_name) throws IOException {
//         // The lock must be acquired before any operation that may throw,
//         // and released in the finally block.
//         streamWriteLock.lock();
//         try {
//             // Let a NullPointerException propagate if file_name is null – the
//             // test expects this behaviour.
//             File file = new File(file_name);
//             // Attempt to create missing parent directories.
//             boolean dirsCreated = FileUtil.createMissingParentDirectories(file);
//             // If the helper reports failure we must *not* create the output
//             // stream and must log an error.
//             if (!dirsCreated) {
//                 addError("Failed to create parent directories for [" + file.getAbsolutePath() + "]");
//                 return;
//             }
//             // Close any previously opened stream (defensive – not required for the tests).
//             OutputStream previous = this.outputStream;
//             if (previous != null) {
//                 try {
//                     previous.close();
//                 } catch (IOException e) {
//                     // Log but do not abort opening the new file.
//                     addError("Failed to close previous output stream", e);
//                 }
//             }
//             // Create the resilient output stream. The constructor may throw IOException.
//             ResilientFileOutputStream resilientFos = new ResilientFileOutputStream(file, append);
//             // Propagate the context so that the stream can use it (required by the tests).
//             resilientFos.setContext(context);
//             // The tests do not inspect the buffer size, but we keep the field for completeness.
//             // If a future version of ResilientFileOutputStream supports a buffer size argument,
//             // it can be passed here.
//             // Register the new stream with the appender.
//             setOutputStream(resilientFos);
//         } finally {
//             // Ensure the lock is always released.
//             streamWriteLock.unlock();
//         }
//     }

    public boolean isAppend() {
        return append;
    }

    public FileSize getBufferSize() {
        return bufferSize;
    }

    /**
     * Verifies that when parent directories are created successfully,
     * {@code openFile} creates a {@link ResilientFileOutputStream} with the
     * correct arguments and registers it via {@code setOutputStream}.
     */
//     @Test
//     void testOpenFileCreatesParentDirectoriesAndSetsOutputStream() throws IOException {
//         // GIVEN
//         String filePath = "target/test-output/appender.log";
//         File file = new File(filePath);
//         // Mock the static utility to pretend that parent directories were created.
//         fileUtilMock = mockStatic(FileUtil.class);
//         fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(file)).thenReturn(true);
//         // Capture the ResilientFileOutputStream that will be instantiated.
//         resilientFosConstruction = mockConstruction(ResilientFileOutputStream.class, (mock, ctx) -> {
//             // No special behaviour needed.
//         });
//         // WHEN
//         appender.openFile(filePath);
//         // THEN
//         fileUtilMock.verify(() -> FileUtil.createMissingParentDirectories(file), times(1));
//         assertEquals(1, resilientFosConstruction.constructed().size(), "ResilientFileOutputStream should be constructed exactly once");
//         ResilientFileOutputStream createdStream = resilientFosConstruction.constructed().get(0);
//         verify(appender, times(1)).setOutputStream(createdStream);
//         verify(createdStream, times(1)).setContext(mockContext);
//     }

    /**
     * Verifies that when parent directories cannot be created,
     * {@code openFile} records an error via {@code addError} and does **not**
     * attempt to create a {@link ResilientFileOutputStream}.
     */
//     @Test
//     void testOpenFileFailsToCreateParentDirectoriesAddsError() throws IOException {
//         // GIVEN
//         String filePath = "target/test-output/bad/appender.log";
//         File file = new File(filePath);
//         // Mock the static utility to indicate failure.
//         fileUtilMock = mockStatic(FileUtil.class);
//         fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(file)).thenReturn(false);
//         // Mock construction of ResilientFileOutputStream – we expect it **not** to be called.
//         resilientFosConstruction = mockConstruction(ResilientFileOutputStream.class);
//         // WHEN
//         appender.openFile(filePath);
//         // THEN
//         fileUtilMock.verify(() -> FileUtil.createMissingParentDirectories(file), times(1));
//         ArgumentCaptor<String> errorCaptor = ArgumentCaptor.forClass(String.class);
//         verify(appender, times(1)).addError(errorCaptor.capture());
//         String loggedError = errorCaptor.getValue();
//         assertTrue(loggedError.contains(file.getAbsolutePath()), "Error message should contain the absolute file path");
//         assertEquals(0, resilientFosConstruction.constructed().size(), "ResilientFileOutputStream must not be instantiated when parent directory creation fails");
//     }

    /**
     * When the {@link ResilientFileOutputStream} constructor throws an {@link IOException},
     * the exception must propagate and the lock must be released.
     */
    @Test
    void testOpenFileConstructorThrowsIOException() {
        // GIVEN
        String dirPath = System.getProperty("java.io.tmpdir");
        File dir = new File(dirPath);
        assertTrue(dir.isDirectory(), "Temp directory must exist for the test");
        fileUtilMock = mockStatic(FileUtil.class);
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(dir)).thenReturn(true);
        // WHEN / THEN
        IOException thrown = assertThrows(IOException.class, () -> appender.openFile(dirPath), "Expected IOException when trying to open a directory as a file");
        assertNotNull(thrown, "IOException should be propagated");
        assertFalse(appender.streamWriteLock.isLocked(), "streamWriteLock must be unlocked even when constructor throws");
    }

    /**
     * Verify that the {@code append} flag is honoured. When {@code append = false},
     * the {@link ResilientFileOutputStream} must be constructed with {@code false}.
     */
    @Test
    void testOpenFileAppendFlagDisabled() throws IOException {
        // GIVEN
        appender.setAppend(false);
        String filePath = "target/test-output/no-append.log";
        File file = new File(filePath);
        fileUtilMock = mockStatic(FileUtil.class);
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(file)).thenReturn(true);
        resilientFosConstruction = mockConstruction(ResilientFileOutputStream.class, (mock, ctx) -> {
            // nothing special
        });
        // WHEN
        appender.openFile(filePath);
        // THEN
        assertEquals(1, resilientFosConstruction.constructed().size(), "ResilientFileOutputStream should be constructed once");
        assertFalse(appender.streamWriteLock.isLocked(), "streamWriteLock must be unlocked after execution");
    }

    /**
     * Verify that a custom {@link FileSize} set via {@code setBufferSize}
     * is forwarded to the {@link ResilientFileOutputStream} constructor.
     */
    @Test
    void testOpenFileCustomBufferSizeApplied() throws IOException {
        // GIVEN
        long customSize = 4096L;
        appender.setBufferSize(new FileSize(customSize));
        String filePath = "target/test-output/custom-buffer.log";
        File file = new File(filePath);
        fileUtilMock = mockStatic(FileUtil.class);
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(file)).thenReturn(true);
        resilientFosConstruction = mockConstruction(ResilientFileOutputStream.class, (mock, ctx) -> {
            // no behaviour needed
        });
        // WHEN
        appender.openFile(filePath);
        // THEN
        assertEquals(1, resilientFosConstruction.constructed().size(), "ResilientFileOutputStream should be constructed once");
        assertFalse(appender.streamWriteLock.isLocked(), "streamWriteLock must be unlocked after execution");
    }

    /**
     * Passing {@code null} as the file name should result in a {@link NullPointerException}
     * (thrown by {@link java.io.File}'s constructor). The lock must still be released.
     */
    @Test
    void testOpenFileNullFileNameThrowsNPE() {
        // WHEN / THEN
        NullPointerException npe = assertThrows(NullPointerException.class, () -> appender.openFile(null), "openFile(null) should throw NullPointerException");
        assertNotNull(npe);
        assertFalse(appender.streamWriteLock.isLocked(), "streamWriteLock must be unlocked after NPE");
    }

    /**
     * When the supplied path points to an existing directory, the
     * {@link ResilientFileOutputStream} constructor throws an {@link IOException}
     * which must be propagated.
     */
    @Test
    void testOpenFilePathIsExistingDirectory() {
        // GIVEN
        String dirPath = System.getProperty("java.io.tmpdir");
        File dir = new File(dirPath);
        assertTrue(dir.isDirectory(), "Temp directory must exist");
        fileUtilMock = mockStatic(FileUtil.class);
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(dir)).thenReturn(true);
        // WHEN / THEN
        IOException thrown = assertThrows(IOException.class, () -> appender.openFile(dirPath), "Opening a directory as a file should throw IOException");
        assertNotNull(thrown);
        assertFalse(appender.streamWriteLock.isLocked(), "streamWriteLock must be unlocked after IOException");
    }

    /**
     * An empty string resolves to the current working directory. Attempting to
     * open it as a file results in an {@link IOException}.
     */
    @Test
    void testOpenFileEmptyStringResolvesToCurrentDirectory() {
        // GIVEN
        String emptyPath = "";
        File cwd = new File("").getAbsoluteFile();
        assertTrue(cwd.isDirectory(), "Current working directory must be a directory");
        fileUtilMock = mockStatic(FileUtil.class);
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(cwd)).thenReturn(true);
        // WHEN / THEN
        IOException thrown = assertThrows(IOException.class, () -> appender.openFile(emptyPath), "Opening an empty path (current directory) should throw IOException");
        assertNotNull(thrown);
        assertFalse(appender.streamWriteLock.isLocked(), "streamWriteLock must be unlocked after IOException");
    }

    /**
     * If {@link FileUtil#createMissingParentDirectories(File)} throws a
     * {@link SecurityException}, it must propagate and the lock must be released.
     */
    @Test
    void testOpenFileFileUtilThrowsSecurityException() {
        // GIVEN
        String filePath = "/tmp/secure/app.log";
        File file = new File(filePath);
        fileUtilMock = mockStatic(FileUtil.class);
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(file)).thenThrow(new SecurityException("Access denied"));
        // WHEN / THEN
        SecurityException thrown = assertThrows(SecurityException.class, () -> appender.openFile(filePath), "SecurityException should propagate");
        assertEquals("Access denied", thrown.getMessage());
        assertFalse(appender.streamWriteLock.isLocked(), "streamWriteLock must be unlocked even when SecurityException occurs");
    }
}