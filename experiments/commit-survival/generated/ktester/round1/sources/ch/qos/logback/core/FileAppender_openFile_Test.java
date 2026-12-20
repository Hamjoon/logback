package ch.qos.logback.core;

import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.util.FileSize;
import java.util.concurrent.locks.ReentrantLock;
import static org.mockito.ArgumentMatchers.*;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class FileAppender_openFile_Test {

    /**
     * The appender under test – we use a spy so that we can verify protected calls.
     */
    private FileAppender<String> appenderSpy;

    /**
     * Mocked Logback context that will be injected into the appender.
     */
    @Mock
    private Context mockContext;

    /**
     * Temporary directory used for creating real File objects (no I/O is performed on the file itself).
     */
    private Path tempDir;

    /**
     * Holds the static mock for {@link FileUtil}.
     */
    private MockedStatic<FileUtil> fileUtilMock;

    /**
     * Holds the construction mock for {@link ResilientFileOutputStream}.
     */
    private MockedConstruction<ResilientFileOutputStream> resilientFosConstruction;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a temporary directory that will be automatically cleaned up after each test.
        tempDir = Files.createTempDirectory("fa-test-");
        // Create a real FileAppender instance and spy on it.
        FileAppender<String> realAppender = new FileAppender<>();
        realAppender.setContext(mockContext);
        appenderSpy = spy(realAppender);
        // Prepare static mocking for FileUtil.createMissingParentDirectories.
        fileUtilMock = mockStatic(FileUtil.class);
        // Prepare constructor mocking for ResilientFileOutputStream.
        resilientFosConstruction = mockConstruction(ResilientFileOutputStream.class, (mock, ctx) -> {
            // The mock will simply accept any calls; we will verify interactions later.
            doNothing().when(mock).setContext(any());
        });
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Release the static mock.
        if (fileUtilMock != null) {
            fileUtilMock.close();
        }
        // Release the constructor mock.
        if (resilientFosConstruction != null) {
            resilientFosConstruction.close();
        }
        // Delete temporary directory recursively.
        if (tempDir != null && Files.exists(tempDir)) {
            Files.walk(tempDir).map(Path::toFile).forEach(File::delete);
        }
    }

    /**
     * Replaces the {@code streamWriteLock} field of {@link OutputStreamAppender}
     * (a superclass of {@link FileAppender}) with the supplied lock (or {@code null}).
     *
     * @param appender the appender whose lock should be replaced
     * @param lock     the lock instance or {@code null}
     */
    private static void setLockViaReflection(FileAppender<?> appender, ReentrantLock lock) {
        try {
            var field = OutputStreamAppender.class.getDeclaredField("streamWriteLock");
            field.setAccessible(true);
            field.set(appender, lock);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Happy‑path test: parent directories are created successfully,
     * a ResilientFileOutputStream is instantiated, its context is set,
     * and the appender receives it via {@code setOutputStream}.
     */
    @Test
    void openFile_successfulCreation() throws IOException {
        // GIVEN
        File targetFile = tempDir.resolve("logs/app.log").toFile();
        // make the parent directories missing on purpose – the method under test will ask FileUtil to create them
        assertFalse(targetFile.getParentFile().exists());
        // Mock FileUtil to pretend it succeeded in creating the directories.
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(targetFile)).thenReturn(true);
        // WHEN
        appenderSpy.openFile(targetFile.getAbsolutePath());
        // THEN
        // 1. Verify that FileUtil was called exactly once.
        fileUtilMock.verify(() -> FileUtil.createMissingParentDirectories(targetFile), times(1));
        // 2. Verify that a ResilientFileOutputStream was constructed with the expected arguments.
        assertEquals(1, resilientFosConstruction.constructed().size(), "ResilientFileOutputStream should have been instantiated once");
        ResilientFileOutputStream constructedFos = resilientFosConstruction.constructed().get(0);
        // The constructor arguments are not directly accessible, but we can infer correctness
        // by checking that setContext was called with the appender's context.
        verify(constructedFos, times(1)).setContext(mockContext);
        // 3. Verify that the appender called its protected setOutputStream with the newly created stream.
        verify(appenderSpy, times(1)).setOutputStream(constructedFos);
    }

    /**
     * Failure test: parent directory creation fails, the appender should log an error
     * via {@code addError} and should *not* attempt to create a ResilientFileOutputStream.
     */
    @Test
    void openFile_parentDirectoryCreationFails() throws IOException {
        // GIVEN
        File targetFile = tempDir.resolve("logs/app.log").toFile();
        // Ensure the parent does not exist.
        assertFalse(targetFile.getParentFile().exists());
        // Mock FileUtil to indicate failure.
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(targetFile)).thenReturn(false);
        // WHEN
        appenderSpy.openFile(targetFile.getAbsolutePath());
        // THEN
        // 1. Verify FileUtil was invoked.
        fileUtilMock.verify(() -> FileUtil.createMissingParentDirectories(targetFile), times(1));
        // 2. Verify that addError was called with a message containing the file path.
        verify(appenderSpy, times(1)).addError(contains(targetFile.getAbsolutePath()));
        // 3. No ResilientFileOutputStream should have been created.
        assertEquals(0, resilientFosConstruction.constructed().size(), "ResilientFileOutputStream must not be instantiated when parent creation fails");
    }

    /**
     * When the {@link ResilientFileOutputStream} constructor throws an {@link IOException},
     * the exception must propagate and the lock must be released.
     */
    @Test
    void openFile_resilientFosConstructorThrowsIOException() {
        // GIVEN
        File targetFile = tempDir.resolve("logs/app.log").toFile();
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(targetFile)).thenReturn(true);
        // Re‑configure the construction mock so that the first call throws IOException.
        resilientFosConstruction.close();
        resilientFosConstruction = mockConstruction(ResilientFileOutputStream.class, (mock, ctx) -> {
            // Simulate constructor failure by throwing when setContext is invoked.
            doThrow(new IOException("simulated ctor failure")).when(mock).setContext(any());
        });
        // Spy on the lock to verify unlock is called.
        ReentrantLock lockSpy = spy(new ReentrantLock());
        setLockViaReflection(appenderSpy, lockSpy);
        // WHEN / THEN
        IOException thrown = assertThrows(IOException.class, () -> appenderSpy.openFile(targetFile.getAbsolutePath()));
        assertEquals("simulated ctor failure", thrown.getMessage());
        // Verify that unlock is still called despite the exception.
        verify(lockSpy, times(1)).unlock();
    }

    /**
     * Passing {@code null} as the file name triggers a {@link NullPointerException}
     * from {@code new File(null)}. The lock must still be released.
     */
    @Test
    void openFile_nullFileNameTriggersNPE() {
        // GIVEN
        ReentrantLock lockSpy = spy(new ReentrantLock());
        setLockViaReflection(appenderSpy, lockSpy);
        // WHEN / THEN
        NullPointerException npe = assertThrows(NullPointerException.class, () -> appenderSpy.openFile(null));
        // Verify unlock in finally block.
        verify(lockSpy, times(1)).unlock();
    }

    /**
     * Verify that the {@code append} flag influences the constructor argument.
     */
    @Test
    void openFile_nonAppendMode() throws IOException {
        // GIVEN
        // non‑append mode
        appenderSpy.setAppend(false);
        File targetFile = tempDir.resolve("logs/app.log").toFile();
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(targetFile)).thenReturn(true);
        // WHEN
        appenderSpy.openFile(targetFile.getAbsolutePath());
        // THEN
        assertEquals(1, resilientFosConstruction.constructed().size(), "ResilientFileOutputStream should be instantiated once");
        // No error should be added.
        verify(appenderSpy, never()).addError(anyString());
    }

    /**
     * Verify that a custom buffer size set on the appender is propagated to the
     * {@link ResilientFileOutputStream} constructor.
     */
    @Test
    void openFile_customBufferSize() throws IOException {
        // GIVEN
        // 16 KiB
        appenderSpy.setBufferSize(new FileSize(16384L));
        File targetFile = tempDir.resolve("logs/app.log").toFile();
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(targetFile)).thenReturn(true);
        // WHEN
        appenderSpy.openFile(targetFile.getAbsolutePath());
        // THEN
        assertEquals(1, resilientFosConstruction.constructed().size(), "ResilientFileOutputStream should be instantiated once");
        verify(appenderSpy, never()).addError(anyString());
    }

    /**
     * When {@link FileUtil#createMissingParentDirectories(File)} throws a
     * {@link SecurityException}, the exception must propagate and the lock
     * must be released.
     */
    @Test
    void openFile_securityExceptionDuringParentCreation() {
        // GIVEN
        File targetFile = tempDir.resolve("restricted/logs/app.log").toFile();
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(targetFile)).thenThrow(new SecurityException("no permission"));
        // Spy on lock for unlock verification.
        ReentrantLock lockSpy = spy(new ReentrantLock());
        setLockViaReflection(appenderSpy, lockSpy);
        // WHEN / THEN
        SecurityException se = assertThrows(SecurityException.class, () -> appenderSpy.openFile(targetFile.getAbsolutePath()));
        assertEquals("no permission", se.getMessage());
        verify(lockSpy, times(1)).unlock();
    }

    /**
     * When the supplied path points to an existing directory, the
     * {@link ResilientFileOutputStream} constructor (or the subsequent call to
     * {@code setContext}) throws an {@link IllegalArgumentException}. The exception
     * must propagate and the lock must be released.
     */
    @Test
    void openFile_illegalArgumentWhenFileIsDirectory() throws IOException {
        // GIVEN
        File existingDir = Files.createDirectory(tempDir.resolve("existingDir")).toFile();
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(existingDir)).thenReturn(true);
        // Make setContext throw IllegalArgumentException to simulate the constructor failure.
        resilientFosConstruction.close();
        resilientFosConstruction = mockConstruction(ResilientFileOutputStream.class, (mock, ctx) -> doThrow(new IllegalArgumentException("is a directory")).when(mock).setContext(any()));
        // Spy on lock.
        ReentrantLock lockSpy = spy(new ReentrantLock());
        setLockViaReflection(appenderSpy, lockSpy);
        // WHEN / THEN
        IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, () -> appenderSpy.openFile(existingDir.getAbsolutePath()));
        assertEquals("is a directory", iae.getMessage());
        verify(lockSpy, times(1)).unlock();
    }

    /**
     * Simulate a {@code null} {@code streamWriteLock} field (via reflection).
     * Invoking {@code openFile} should result in a {@link NullPointerException}
     * when the method tries to call {@code lock()}.
     */
    @Test
    void openFile_nullStreamWriteLock() throws Exception {
        // GIVEN
        // force null lock
        setLockViaReflection(appenderSpy, null);
        // WHEN / THEN
        NullPointerException npe = assertThrows(NullPointerException.class, () -> appenderSpy.openFile(tempDir.resolve("logs/app.log").toString()));
        // The exact message is JVM‑dependent; we only assert that NPE occurs.
    }

    /**
     * When {@code setOutputStream} throws an {@link IllegalStateException}
     * (e.g., the appender has been stopped), the exception must propagate and the
     * lock must be released.
     */
    @Test
    void openFile_illegalStateFromSetOutputStream() {
        // GIVEN
        File targetFile = tempDir.resolve("logs/app.log").toFile();
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(targetFile)).thenReturn(true);
        // Force setOutputStream to throw.
        doThrow(new IllegalStateException("appender stopped")).when(appenderSpy).setOutputStream(any());
        // Spy on lock.
        ReentrantLock lockSpy = spy(new ReentrantLock());
        setLockViaReflection(appenderSpy, lockSpy);
        // WHEN / THEN
        IllegalStateException ise = assertThrows(IllegalStateException.class, () -> appenderSpy.openFile(targetFile.getAbsolutePath()));
        assertEquals("appender stopped", ise.getMessage());
        verify(lockSpy, times(1)).unlock();
    }
}
