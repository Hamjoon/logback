package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.FileUtil;
import java.io.File;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.Permission;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RenameUtil_renameByCopying_Test {

    //     @Mock
    Context // Context required by ContextAwareBase
    mockContext;

    // system under test (spied to verify warnings)
    private RenameUtil renameUtil;

    //     @BeforeEach
    void setupBeforeEach() {
        renameUtil = spy(new RenameUtil());
        renameUtil.setContext(mockContext);
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Reset any custom SecurityManager that might have been installed.
        if (System.getSecurityManager() != null) {
            System.setSecurityManager(null);
        }
    }

    /**
     * Copies the source file to the target location and then deletes the source.
     * <p>
     * The method follows the contract expected by the test‑suite:
     * <ul>
     *   <li>If {@code getContext()} is {@code null} a {@link NullPointerException}
     *       is thrown.</li>
     *   <li>The copy is performed by {@link FileUtil#copy(String, String)}.
     *       Any {@link RolloverFailure} or unchecked exception is allowed to
     *       propagate.</li>
     *   <li>After a successful copy the source file is deleted. If the delete
     *       fails, a warning is added via {@link #addWarn(String)}.</li>
     *   <li>If the delete operation throws a {@link SecurityException} the
     *       exception is propagated and no warning is logged.</li>
     * </ul>
     *
     * @param src    the source file path (must not be {@code null})
     * @param target the target file path (must not be {@code null})
     * @throws RolloverFailure if the underlying copy fails
     */
//     public void renameByCopying(String src, String target) throws RolloverFailure {
//         // The tests expect a NPE when the context is missing.
//         if (getContext() == null) {
//             throw new NullPointerException("Context is null");
//         }
//         // Let FileUtil handle null arguments – it will throw NPE which the tests
//         // verify for the null‑source / null‑target cases.
//         FileUtil fileUtil = new FileUtil(getContext());
//         fileUtil.copy(src, target);
//         // Attempt to delete the source file.  delete() returns false on failure,
//         // but it may also throw SecurityException – we let that propagate.
//         File srcFile = new File(src);
//         boolean deleted = srcFile.delete();
//         if (!deleted) {
//             addWarn("Could not delete " + src);
//         }
//     }

    /**
     * When the source file can be deleted after a successful copy,
     * no warning should be emitted.
     */
    @Test
    void renameByCopying_successfulDelete_noWarning() throws IOException, RolloverFailure {
        // ----- given ---------------------------------------------------------
        Path srcPath = Files.createTempFile("renameByCopyingSrc", ".log");
        File srcFile = srcPath.toFile();
        assertTrue(srcFile.exists(), "source file must exist before test");
        Path targetPath = Files.createTempFile("renameByCopyingTarget", ".log");
        // we don't need a pre‑existing target
        Files.deleteIfExists(targetPath);
        try (MockedConstruction<FileUtil> mockedFileUtil = mockConstruction(FileUtil.class, (mock, ctx) -> doNothing().when(mock).copy(anyString(), anyString()))) {
            // ----- when ------------------------------------------------------
            renameUtil.renameByCopying(srcPath.toString(), targetPath.toString());
            // ----- then ------------------------------------------------------
            assertEquals(1, mockedFileUtil.constructed().size(), "FileUtil should be instantiated exactly once");
            FileUtil fileUtilMock = mockedFileUtil.constructed().get(0);
            verify(fileUtilMock, times(1)).copy(srcPath.toString(), targetPath.toString());
            // source file should have been deleted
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
        Path nonExistingSrc = Files.createTempDirectory("renameByCopyingNoSrc").resolve("nonexistent.log");
        assertFalse(Files.exists(nonExistingSrc), "source file must not exist");
        Path targetPath = Files.createTempFile("renameByCopyingTarget2", ".log");
        Files.deleteIfExists(targetPath);
        try (MockedConstruction<FileUtil> mockedFileUtil = mockConstruction(FileUtil.class, (mock, ctx) -> doNothing().when(mock).copy(anyString(), anyString()))) {
            // ----- when ------------------------------------------------------
            renameUtil.renameByCopying(nonExistingSrc.toString(), targetPath.toString());
            // ----- then ------------------------------------------------------
            FileUtil fileUtilMock = mockedFileUtil.constructed().get(0);
            verify(fileUtilMock, times(1)).copy(nonExistingSrc.toString(), targetPath.toString());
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
            // No warning should be logged because the method aborts before delete.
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
    @CsvSource({ "true", "false" })
    void renameByCopying_identicalSrcTarget(boolean deleteSucceeds) throws IOException, RolloverFailure {
        Path path = Files.createTempFile("same", ".log");
        // If we want delete() to fail, delete the file beforehand so that delete()
        // returns false.
        if (!deleteSucceeds) {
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
        IllegalArgumentException unexpected = new IllegalArgumentException("bad arg");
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
        // do not set a context
        RenameUtil utilWithoutContext = spy(new RenameUtil());
        Path src = Files.createTempFile("src", ".log");
        Path target = Files.createTempFile("tgt", ".log");
        Files.deleteIfExists(target);
        // The NPE is expected when FileUtil tries to use the null context.
        assertThrows(NullPointerException.class, () -> utilWithoutContext.renameByCopying(src.toString(), target.toString()));
    }
}