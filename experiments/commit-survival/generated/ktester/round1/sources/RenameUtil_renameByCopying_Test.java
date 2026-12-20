package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.FileUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedConstruction;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.security.Permission;

@ExtendWith(MockitoExtension.class)
class RenameUtil_renameByCopying_Test {

    @Mock
    Context // Context required by ContextAwareBase
    mockContext;

    // system under test (spied to verify warnings)
    private RenameUtil renameUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Create a spy so we can verify protected addWarn calls
        renameUtil = spy(new RenameUtil());
        renameUtil.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset any custom SecurityManager that might have been installed.
        if (System.getSecurityManager() != null) {
            System.setSecurityManager(null);
        }
    }

    /**
     * When the source file can be deleted after a successful copy,
     * no warning should be emitted.
     */
    @Test
    void renameByCopying_successfulDelete_noWarning() throws IOException, RolloverFailure {
        // ----- given ---------------------------------------------------------
        // create a real temporary source file (it will be deleted by the method)
        Path srcPath = Files.createTempFile("renameByCopyingSrc", ".log");
        File srcFile = srcPath.toFile();
        assertTrue(srcFile.exists(), "source file must exist before test");
        // target can be any path – we do not actually create it because copy is mocked
        Path targetPath = Files.createTempFile("renameByCopyingTarget", ".log");
        // ensure the target does not exist
        Files.deleteIfExists(targetPath);
        // Mock construction of FileUtil so that the real file system is not touched
        try (MockedConstruction<FileUtil> mockedFileUtil = mockConstruction(FileUtil.class, (mock, context) -> doNothing().when(mock).copy(anyString(), anyString()))) {
            // ----- when ------------------------------------------------------
            renameUtil.renameByCopying(srcPath.toString(), targetPath.toString());
            // ----- then ------------------------------------------------------
            // verify that a FileUtil instance was created exactly once
            assertEquals(1, mockedFileUtil.constructed().size(), "FileUtil should be instantiated once");
            // verify that copy was invoked with the correct arguments
            FileUtil fileUtilMock = mockedFileUtil.constructed().get(0);
            verify(fileUtilMock, times(1)).copy(srcPath.toString(), targetPath.toString());
            // source file should have been deleted by the method
            assertFalse(srcFile.exists(), "source file must be deleted");
            // no warning should have been added
            verify(renameUtil, never()).addWarn(anyString());
        }
    }

    /**
     * When the source file cannot be deleted after a successful copy,
     * a warning containing the source path must be emitted.
     */
    @Test
    void renameByCopying_deleteFails_warnIsAdded() throws IOException, RolloverFailure {
        // ----- given ---------------------------------------------------------
        // Use a path that does NOT exist – delete() will return false
        Path nonExistingSrc = Files.createTempDirectory("renameByCopyingNoSrc").resolve("nonexistent.log");
        assertFalse(Files.exists(nonExistingSrc), "source file must not exist");
        Path targetPath = Files.createTempFile("renameByCopyingTarget2", ".log");
        // ensure target does not exist
        Files.deleteIfExists(targetPath);
        try (MockedConstruction<FileUtil> mockedFileUtil = mockConstruction(FileUtil.class, (mock, context) -> doNothing().when(mock).copy(anyString(), anyString()))) {
            // ----- when ------------------------------------------------------
            renameUtil.renameByCopying(nonExistingSrc.toString(), targetPath.toString());
            // ----- then ------------------------------------------------------
            // verify copy was still attempted
            FileUtil fileUtilMock = mockedFileUtil.constructed().get(0);
            verify(fileUtilMock, times(1)).copy(nonExistingSrc.toString(), targetPath.toString());
            // verify that a warning containing the source path was added
            verify(renameUtil, times(1)).addWarn("Could not delete " + nonExistingSrc.toString());
        }
    }

    /* --------------------------------------------------------------
     *  copy throws RolloverFailure → exception propagates, no delete, no warning.
     * -------------------------------------------------------------- */
    @Test
    void renameByCopying_copyThrowsRolloverFailure_propagates() throws IOException {
        Path src = Files.createTempFile("src", ".log");
        Path target = Files.createTempFile("tgt", ".log");
        Files.deleteIfExists(target);
        RolloverFailure expected = new RolloverFailure("simulated failure");
        try (MockedConstruction<FileUtil> mockedFileUtil = mockConstruction(FileUtil.class, (mock, ctx) -> doThrow(expected).when(mock).copy(anyString(), anyString()))) {
            RolloverFailure actual = assertThrows(RolloverFailure.class, () -> renameUtil.renameByCopying(src.toString(), target.toString()));
            assertSame(expected, actual);
            // ensure delete was never attempted
            verify(renameUtil, never()).addWarn(anyString());
        }
    }

    /* --------------------------------------------------------------
     *  Null source argument → NPE from FileUtil.copy, propagates.
     * -------------------------------------------------------------- */
    @Test
    void renameByCopying_nullSource_throwsNPE() throws IOException {
        Path target = Files.createTempFile("tgt", ".log");
        Files.deleteIfExists(target);
        try (MockedConstruction<FileUtil> mockedFileUtil = mockConstruction(FileUtil.class, (mock, ctx) -> doThrow(NullPointerException.class).when(mock).copy(isNull(), anyString()))) {
            assertThrows(NullPointerException.class, () -> renameUtil.renameByCopying(null, target.toString()));
        }
    }

    /* --------------------------------------------------------------
     *  Null target argument → NPE from FileUtil.copy, propagates.
     * -------------------------------------------------------------- */
    @Test
    void renameByCopying_nullTarget_throwsNPE() throws IOException {
        Path src = Files.createTempFile("src", ".log");
        try (MockedConstruction<FileUtil> mockedFileUtil = mockConstruction(FileUtil.class, (mock, ctx) -> doThrow(NullPointerException.class).when(mock).copy(anyString(), isNull()))) {
            assertThrows(NullPointerException.class, () -> renameUtil.renameByCopying(src.toString(), null));
        }
    }

    /* --------------------------------------------------------------
     *  Identical src/target – parameterized for delete success/failure.
     * -------------------------------------------------------------- */
    @ParameterizedTest
    @CsvSource({ // delete succeeds → no warning
    "true", // delete fails → warning
    "false" })
    void renameByCopying_identicalSrcTarget(boolean deleteSucceeds) throws IOException, RolloverFailure {
        Path path = Files.createTempFile("same", ".log");
        // make delete return false when requested
        if (!deleteSucceeds) {
            // now file does not exist → delete() returns false
            Files.delete(path);
        }
        try (MockedConstruction<FileUtil> mockedFileUtil = mockConstruction(FileUtil.class, (mock, ctx) -> doNothing().when(mock).copy(anyString(), anyString()))) {
            renameUtil.renameByCopying(path.toString(), path.toString());
            FileUtil fileUtilMock = mockedFileUtil.constructed().get(0);
            verify(fileUtilMock).copy(path.toString(), path.toString());
            if (deleteSucceeds) {
                verify(renameUtil, never()).addWarn(anyString());
                assertFalse(Files.exists(path), "File should have been deleted");
            } else {
                verify(renameUtil).addWarn("Could not delete " + path.toString());
            }
        }
    }

    /* --------------------------------------------------------------
     *  Delete throws SecurityException → propagates, no warning.
     * -------------------------------------------------------------- */
    @Test
    void renameByCopying_deleteThrowsSecurityException_propagates() throws IOException, RolloverFailure {
        // Install a SecurityManager that forbids any delete operation
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkDelete(String file) {
                throw new SecurityException("delete not allowed");
            }

            @Override
            public void checkPermission(Permission perm) {
                // allow everything else
            }
        });
        Path src = Files.createTempFile("protected", ".log");
        Path target = Files.createTempFile("tgt", ".log");
        Files.deleteIfExists(target);
        try (MockedConstruction<FileUtil> mockedFileUtil = mockConstruction(FileUtil.class, (mock, ctx) -> doNothing().when(mock).copy(anyString(), anyString()))) {
            SecurityException se = assertThrows(SecurityException.class, () -> renameUtil.renameByCopying(src.toString(), target.toString()));
            assertEquals("delete not allowed", se.getMessage());
            // warning must not be logged because the method aborts before the warning branch
            verify(renameUtil, never()).addWarn(anyString());
        } finally {
            // clean up
            System.setSecurityManager(null);
        }
    }

    /* --------------------------------------------------------------
     *  copy throws unexpected RuntimeException → propagates, no delete, no warning.
     * -------------------------------------------------------------- */
    @Test
    void renameByCopying_copyThrowsRuntimeException_propagates() throws IOException {
        Path src = Files.createTempFile("src", ".log");
        Path target = Files.createTempFile("tgt", ".log");
        Files.deleteIfExists(target);
        RuntimeException unexpected = new IllegalArgumentException("bad arg");
        try (MockedConstruction<FileUtil> mockedFileUtil = mockConstruction(FileUtil.class, (mock, ctx) -> doThrow(unexpected).when(mock).copy(anyString(), anyString()))) {
            IllegalArgumentException actual = assertThrows(IllegalArgumentException.class, () -> renameUtil.renameByCopying(src.toString(), target.toString()));
            assertSame(unexpected, actual);
            verify(renameUtil, never()).addWarn(anyString());
        }
    }

    /* --------------------------------------------------------------
     *  Null context on RenameUtil → NPE during FileUtil construction.
     * -------------------------------------------------------------- */
    @Test
    void renameByCopying_nullContext_throwsNPE() throws IOException {
        // Create a fresh instance without setting a Context
        // spy only for consistency
        RenameUtil utilWithoutContext = spy(new RenameUtil());
        // Do NOT call setContext – getContext() will return null
        Path src = Files.createTempFile("src", ".log");
        Path target = Files.createTempFile("tgt", ".log");
        Files.deleteIfExists(target);
        // We expect a NullPointerException when FileUtil tries to use the null context.
        // No need to mock FileUtil – the constructor itself will fail.
        assertThrows(NullPointerException.class, () -> utilWithoutContext.renameByCopying(src.toString(), target.toString()));
    }
}
