package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.nio.file.Files;
import static org.mockito.ArgumentMatchers.*;
import ch.qos.logback.core.Context;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RenameUtil_rename_Test {

    @Mock
    Context mockContext;

    @Spy
    RenameUtil // a spy so we can stub protected helpers
    renameUtil;

    @BeforeEach
    void setupBeforeEach() {
        // initialise a fresh spy for each test and inject the mocked Context
        renameUtil = spy(new RenameUtil());
        renameUtil.setContext(mockContext);
    }

    @Test
    void rename_whenSourceEqualsTarget_shouldWarnAndReturn() throws Exception {
        // given
        String src = "someFile.log";
        String target = "someFile.log";
        // when
        renameUtil.rename(src, target);
        // then
        verify(renameUtil).addWarn(contains("Source and target files are the same"));
        // no exception, method simply returns
    }

    @Test
    void rename_whenSourceDoesNotExist_shouldThrowRolloverFailure(@TempDir Path tempDir) {
        // given
        String src = tempDir.resolve("nonexistent.log").toString();
        String target = tempDir.resolve("target.log").toString();
        // when / then
        RolloverFailure ex = assertThrows(RolloverFailure.class, () -> renameUtil.rename(src, target));
        assertTrue(ex.getMessage().contains("does not exist"));
    }

    @Test
    void rename_whenRenameSucceeds_shouldCreateTargetAndLogInfo(@TempDir Path tempDir) throws Exception {
        // given
        File srcFile = tempDir.resolve("src.log").toFile();
        assertTrue(srcFile.createNewFile());
        String src = srcFile.getAbsolutePath();
        String target = tempDir.resolve("target.log").toString();
        // when
        renameUtil.rename(src, target);
        // then
        File targetFile = new File(target);
        assertTrue(targetFile.exists(), "target file must exist after successful rename");
        assertFalse(srcFile.exists(), "source file must be gone after successful rename");
        verify(renameUtil).addInfo(contains("Renaming file"));
        verify(renameUtil, never()).renameByCopying(anyString(), anyString());
    }

    @Test
    void rename_whenRenameFailsAndDifferentVolumes_shouldFallbackToCopying(@TempDir Path tempDir) throws Exception {
        // given
        File srcFile = tempDir.resolve("src.log").toFile();
        assertTrue(srcFile.createNewFile());
        // create a directory where the target will be – renameTo will fail
        File targetDir = tempDir.resolve("targetDir").toFile();
        assertTrue(targetDir.mkdir());
        String src = srcFile.getAbsolutePath();
        String target = new File(targetDir, "target.log").getAbsolutePath();
        // stub helpers
        doReturn(true).when(renameUtil).areOnDifferentVolumes(any(File.class), any(File.class));
        // we don't want the real copy implementation to run – just verify it is invoked
        doNothing().when(renameUtil).renameByCopying(anyString(), anyString());
        // when
        renameUtil.rename(src, target);
        // then
        verify(renameUtil).addWarn(contains("Detected different file systems"));
        verify(renameUtil).renameByCopying(eq(src), eq(target));
    }

    @Test
    void rename_whenRenameFailsAndSameVolume_shouldLogWarnings(@TempDir Path tempDir) throws Exception {
        // given
        File srcFile = tempDir.resolve("src.log").toFile();
        assertTrue(srcFile.createNewFile());
        // make target a directory so renameTo fails
        File targetDir = tempDir.resolve("targetDir").toFile();
        assertTrue(targetDir.mkdir());
        String src = srcFile.getAbsolutePath();
        String target = new File(targetDir, "target.log").getAbsolutePath();
        // stub helpers
        doReturn(false).when(renameUtil).areOnDifferentVolumes(any(File.class), any(File.class));
        // when
        renameUtil.rename(src, target);
        // then
        verify(renameUtil).addWarn(contains("Failed to rename file"));
        verify(renameUtil).addWarn(contains("Please consider leaving the [file] option"));
        verify(renameUtil).addWarn(contains(RenameUtil.RENAMING_ERROR_URL));
        verify(renameUtil, never()).renameByCopying(anyString(), anyString());
    }

    @Test
    void rename_whenCreateMissingTargetDirsThrows_propagatesException(@TempDir Path tempDir) throws Exception {
        // given: source file exists, but creating missing target dirs fails
        File srcFile = tempDir.resolve("src.log").toFile();
        assertTrue(srcFile.createNewFile());
        String src = srcFile.getAbsolutePath();
        String target = tempDir.resolve("unwritable/dir/target.log").toString();
        // stub the directory‑creation helper to throw
        doThrow(new RolloverFailure("cannot create target dirs")).when(renameUtil).createMissingTargetDirsIfNecessary(any(File.class));
        // when / then
        RolloverFailure ex = assertThrows(RolloverFailure.class, () -> renameUtil.rename(src, target));
        assertTrue(ex.getMessage().contains("cannot create target dirs"));
        // verify that renameByCopying was never reached
        verify(renameUtil, never()).renameByCopying(anyString(), anyString());
    }

    @Test
    void rename_whenAreOnDifferentVolumesReturnsNull_logsWarningsNoCopy(@TempDir Path tempDir) throws Exception {
        // given: source exists, renameTo will fail (target is a directory)
        File srcFile = tempDir.resolve("src.log").toFile();
        assertTrue(srcFile.createNewFile());
        File targetDir = tempDir.resolve("targetDir").toFile();
        assertTrue(targetDir.mkdir());
        String src = srcFile.getAbsolutePath();
        String target = new File(targetDir, "target.log").getAbsolutePath();
        // stub areOnDifferentVolumes to return null
        doReturn(null).when(renameUtil).areOnDifferentVolumes(any(File.class), any(File.class));
        // when
        renameUtil.rename(src, target);
        // then: same behaviour as the "same volume" branch
        verify(renameUtil).addWarn(contains("Failed to rename file"));
        verify(renameUtil).addWarn(contains("Please consider leaving the [file] option"));
        verify(renameUtil).addWarn(contains(RenameUtil.RENAMING_ERROR_URL));
        verify(renameUtil, never()).renameByCopying(anyString(), anyString());
    }

    @Test
    void rename_whenRenameFailsAndDifferentVolumes_andRenameByCopyingThrows_propagatesException(@TempDir Path tempDir) throws Exception {
        // given: source exists, renameTo fails, different volumes, copy fails
        File srcFile = tempDir.resolve("src.log").toFile();
        assertTrue(srcFile.createNewFile());
        File targetDir = tempDir.resolve("targetDir").toFile();
        assertTrue(targetDir.mkdir());
        String src = srcFile.getAbsolutePath();
        String target = new File(targetDir, "target.log").getAbsolutePath();
        // stub helper methods
        doReturn(true).when(renameUtil).areOnDifferentVolumes(any(File.class), any(File.class));
        doThrow(new RolloverFailure("copy failed")).when(renameUtil).renameByCopying(eq(src), eq(target));
        // when / then
        RolloverFailure ex = assertThrows(RolloverFailure.class, () -> renameUtil.rename(src, target));
        assertTrue(ex.getMessage().contains("copy failed"));
        verify(renameUtil).addWarn(contains("Detected different file systems"));
    }

    @Test
    void rename_whenSourceIsNull_throwsNullPointerException() {
        // given
        String src = null;
        String target = "/tmp/target.log";
        // when / then
        assertThrows(NullPointerException.class, () -> renameUtil.rename(src, target));
    }

    @Test
    void rename_whenTargetIsEmptyString_logsFailureNoCopy(@TempDir Path tempDir) throws Exception {
        // given: source file exists, target is empty string (represents cwd)
        File srcFile = tempDir.resolve("src.log").toFile();
        assertTrue(srcFile.createNewFile());
        String src = srcFile.getAbsolutePath();
        // empty target
        String target = "";
        // stub areOnDifferentVolumes to false (same volume)
        doReturn(false).when(renameUtil).areOnDifferentVolumes(any(File.class), any(File.class));
        // when
        renameUtil.rename(src, target);
        // then: rename fails, appropriate warnings are emitted, no copy attempt
        verify(renameUtil).addWarn(contains("Failed to rename file"));
        verify(renameUtil).addWarn(contains("Please consider leaving the [file] option"));
        verify(renameUtil, never()).renameByCopying(anyString(), anyString());
    }

    @Test
    void rename_whenCanonicalSameButDifferentStrings_logsInfoAndSucceeds(@TempDir Path tempDir) throws Exception {
        // given: source file exists, target path is a different string but resolves to the same file
        File srcFile = tempDir.resolve("source.log").toFile();
        assertTrue(srcFile.createNewFile());
        // "./" component makes the string different while still pointing to the same file
        String src = srcFile.getAbsolutePath();
        String target = srcFile.getParent() + File.separator + "." + File.separator + srcFile.getName();
        // when
        renameUtil.rename(src, target);
        // then: early‑exit warning must NOT be logged, info about renaming must be present
        verify(renameUtil, never()).addWarn(contains("Source and target files are the same"));
        verify(renameUtil).addInfo(contains("Renaming file"));
        // renameByCopying must not be invoked because renameTo succeeds (same location)
        verify(renameUtil, never()).renameByCopying(anyString(), anyString());
        // The file should still exist after the operation
        assertTrue(new File(src).exists(), "source file should still exist after renaming to the same location");
    }

    @Test
    void rename_whenTargetIsNull_throwsNullPointerException(@TempDir Path tempDir) throws Exception {
        // given: source file exists, target is null
        File srcFile = tempDir.resolve("src.log").toFile();
        assertTrue(srcFile.createNewFile());
        String src = srcFile.getAbsolutePath();
        String target = null;
        // when / then
        assertThrows(NullPointerException.class, () -> renameUtil.rename(src, target));
    }
}
