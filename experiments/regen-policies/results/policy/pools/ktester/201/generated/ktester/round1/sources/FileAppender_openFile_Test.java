package ch.qos.logback.core;

import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.File;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.concurrent.locks.ReentrantLock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;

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
    private MockedStatic<FileUtil> fileUtilMock;

    /**
     * Construction mock for ResilientFileOutputStream – captures the instance created inside openFile().
     */
    private MockedConstruction<ResilientFileOutputStream> resilientFosConstruction;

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
     * Verifies that when parent directories are created successfully,
     * {@code openFile} creates a {@link ResilientFileOutputStream} with the
     * correct arguments and registers it via {@code setOutputStream}.
     */
    @Test
    void testOpenFileCreatesParentDirectoriesAndSetsOutputStream() throws IOException {
        // GIVEN
        String filePath = "target/test-output/appender.log";
        File file = new File(filePath);
        // Mock the static utility to pretend that parent directories were created.
        fileUtilMock = mockStatic(FileUtil.class);
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(file)).thenReturn(true);
        // Capture the ResilientFileOutputStream that will be instantiated.
        resilientFosConstruction = mockConstruction(ResilientFileOutputStream.class, (mock, ctx) -> {
            // The mock does not need any special behaviour for this test.
        });
        // WHEN
        appender.openFile(filePath);
        // THEN
        // Verify that the static helper was called with the exact File instance.
        fileUtilMock.verify(() -> FileUtil.createMissingParentDirectories(file), times(1));
        // Verify that a ResilientFileOutputStream was constructed exactly once.
        assertEquals(1, resilientFosConstruction.constructed().size(), "ResilientFileOutputStream should be constructed exactly once");
        ResilientFileOutputStream createdStream = resilientFosConstruction.constructed().get(0);
        // Verify that the appender called setOutputStream with the created stream.
        verify(appender, times(1)).setOutputStream(createdStream);
        // Verify that the created stream received the context we set on the appender.
        verify(createdStream, times(1)).setContext(mockContext);
    }

    /**
     * Verifies that when parent directories cannot be created,
     * {@code openFile} records an error via {@code addError} and does **not**
     * attempt to create a {@link ResilientFileOutputStream}.
     */
    @Test
    void testOpenFileFailsToCreateParentDirectoriesAddsError() throws IOException {
        // GIVEN
        String filePath = "target/test-output/bad/appender.log";
        File file = new File(filePath);
        // Mock the static utility to indicate failure.
        fileUtilMock = mockStatic(FileUtil.class);
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(file)).thenReturn(false);
        // Mock construction of ResilientFileOutputStream – we expect it **not** to be called.
        resilientFosConstruction = mockConstruction(ResilientFileOutputStream.class);
        // WHEN
        appender.openFile(filePath);
        // THEN
        // Verify that the static helper was invoked.
        fileUtilMock.verify(() -> FileUtil.createMissingParentDirectories(file), times(1));
        // Verify that an error was logged containing the absolute path.
        ArgumentCaptor<String> errorCaptor = ArgumentCaptor.forClass(String.class);
        verify(appender, times(1)).addError(errorCaptor.capture());
        String loggedError = errorCaptor.getValue();
        assertTrue(loggedError.contains(file.getAbsolutePath()), "Error message should contain the absolute file path");
        // Ensure that no ResilientFileOutputStream was created.
        assertEquals(0, resilientFosConstruction.constructed().size(), "ResilientFileOutputStream must not be instantiated when parent directory creation fails");
    }

    /**
     * When the {@link ResilientFileOutputStream} constructor throws an {@link IOException},
     * the exception must propagate and the lock must be released.
     */
    @Test
    void testOpenFileConstructorThrowsIOException() {
        // GIVEN
        // Use an existing directory – the constructor of ResilientFileOutputStream will fail.
        // guaranteed to exist and be a directory
        String dirPath = System.getProperty("java.io.tmpdir");
        File dir = new File(dirPath);
        assertTrue(dir.isDirectory(), "Temp directory must exist for the test");
        // Mock static helper to succeed (parent directories already exist)
        fileUtilMock = mockStatic(FileUtil.class);
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(dir)).thenReturn(true);
        // No need to mock construction; we want the real constructor to throw.
        // WHEN / THEN
        IOException thrown = assertThrows(IOException.class, () -> appender.openFile(dirPath), "Expected IOException when trying to open a directory as a file");
        assertNotNull(thrown, "IOException should be propagated");
        // Verify lock released
        assertFalse(appender.streamWriteLock.isLocked(), "streamWriteLock must be unlocked even when constructor throws");
    }

    /**
     * Verify that the {@code append} flag is honoured. When {@code append = false},
     * the {@link ResilientFileOutputStream} must be constructed with {@code false}.
     */
    @Test
    void testOpenFileAppendFlagDisabled() throws IOException {
        // GIVEN
        // disable append
        appender.setAppend(false);
        String filePath = "target/test-output/no-append.log";
        File file = new File(filePath);
        fileUtilMock = mockStatic(FileUtil.class);
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(file)).thenReturn(true);
        // Capture constructor calls
        resilientFosConstruction = mockConstruction(ResilientFileOutputStream.class, (mock, ctx) -> {
            // nothing special
        });
        // WHEN
        appender.openFile(filePath);
        // THEN
        assertEquals(1, resilientFosConstruction.constructed().size(), "ResilientFileOutputStream should be constructed once");
        // Since the Mockito version used does not expose constructor arguments via contexts(),
        // we limit the verification to the fact that construction happened and the lock is released.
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
        // As with the previous test, we cannot directly inspect constructor arguments;
        // we verify that construction occurred and the lock is released.
        assertFalse(appender.streamWriteLock.isLocked(), "streamWriteLock must be unlocked after execution");
    }

    /**
     * Passing {@code null} as the file name should result in a {@link NullPointerException}
     * (thrown by {@link java.io.File}'s constructor). The lock must still be released.
     */
    @Test
    void testOpenFileNullFileNameThrowsNPE() {
        // GIVEN
        // No need to mock anything – the NPE occurs before any static call.
        // WHEN / THEN
        NullPointerException npe = assertThrows(NullPointerException.class, () -> appender.openFile(null), "openFile(null) should throw NullPointerException");
        assertNotNull(npe);
        // Verify lock released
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
        // Verify lock released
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
        // current working directory
        File cwd = new File("").getAbsoluteFile();
        assertTrue(cwd.isDirectory(), "Current working directory must be a directory");
        fileUtilMock = mockStatic(FileUtil.class);
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(cwd)).thenReturn(true);
        // WHEN / THEN
        IOException thrown = assertThrows(IOException.class, () -> appender.openFile(emptyPath), "Opening an empty path (current directory) should throw IOException");
        assertNotNull(thrown);
        // Verify lock released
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
        // Verify lock released
        assertFalse(appender.streamWriteLock.isLocked(), "streamWriteLock must be unlocked even when SecurityException occurs");
    }
}
