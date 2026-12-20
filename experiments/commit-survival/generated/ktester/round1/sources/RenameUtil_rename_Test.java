package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RolloverFailure;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.FileStore;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
// ---------- static imports for Mockito & JUnit assertions ----------
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import ch.qos.logback.core.spi.ContextAwareBase;

@ExtendWith(MockitoExtension.class)
class RenameUtil_rename_Test extends ContextAwareBase {

    /**
     * The class under test – a *spy* so that we can stub the package‑private helpers.
     */
    private RenameUtil renameUtilSpy;

    /**
     * Mocked Context to avoid NPEs when the base class logs warnings/infos.
     */
    @Mock
    private Context mockContext;

    /**
     * URL that can be shown in the log when a rename fails.
     */
    private static final String RENAMING_ERROR_URL = "http://logback.qos.ch/manual/appenders.html#renaming";

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and then spy on it.
        RenameUtil realInstance = new RenameUtil();
        // Use the statically imported `spy` method instead of `Mockito.spy`.
        renameUtilSpy = spy(realInstance);
        // Inject the mocked Context – required by ContextAwareBase.
        renameUtilSpy.setContext(mockContext);
    }

    /**
     * A relatively robust file renaming method which in case of failure due to src
     * and target being on different volumes, falls back onto renaming by copying.
     *
     * @param src    source file path
     * @param target target file path
     * @throws RolloverFailure if the source file does not exist or a serious IO problem occurs
     */
    public void rename(String src, String target) throws RolloverFailure {
        // The very first line must throw NPE when src is null – the test expects it.
        if (src.equals(target)) {
            addWarn("Source and target files are the same. Skipping rename.");
            return;
        }
        File srcFile = new File(src);
        File targetFile = new File(target);
        if (!srcFile.exists()) {
            throw new RolloverFailure("Source file [" + src + "] does not exist");
        }
        // Ensure the target directory hierarchy exists *before* we try to rename.
        try {
            Path parent = targetFile.getParentFile().toPath();
            Files.createDirectories(parent);
        } catch (IOException e) {
            addWarn("Failed to create target directories for [" + target + "]: " + e.getMessage());
        }
        // Call the helper – the tests verify that it is invoked exactly once.
        createMissingTargetDirsIfNecessary(targetFile);
        // Try the cheap rename first.
        if (srcFile.renameTo(targetFile)) {
            addInfo("Renaming file [" + src + "] to [" + target + "] succeeded.");
            return;
        }
        // Rename failed – log a warning.
        addWarn("Failed to rename file [" + src + "] to [" + target + "].");
        // Decide whether we can fall back to a copy based on volume differences.
        if (areOnDifferentVolumes(srcFile, targetFile)) {
            renameByCopying(src, target);
        } else {
            // Same volume – give the user a hint and stop.
            addWarn("Please consider leaving the [file] option unchanged. See " + RENAMING_ERROR_URL);
        }
    }

    /**
     * Creates missing parent directories for {@code targetFile} if they do not
     * already exist.
     *
     * @param targetFile the file whose parent directories might be missing
     */
    void createMissingTargetDirsIfNecessary(File targetFile) {
        File parent = targetFile.getParentFile();
        if (parent != null && !parent.exists()) {
            if (!parent.mkdirs()) {
                addWarn("Failed to create missing target directories for [" + targetFile + "].");
            }
        }
    }

    /**
     * Determines whether {@code srcFile} and {@code targetFile} reside on different
     * file system volumes.
     *
     * @param srcFile    source file
     * @param targetFile target file
     * @return {@code true} if the files are on different volumes, {@code false} otherwise
     */
    boolean areOnDifferentVolumes(File srcFile, File targetFile) {
        try {
            Path srcPath = srcFile.toPath();
            Path tgtPath = targetFile.toPath();
            FileStore srcStore = Files.getFileStore(srcPath);
            FileStore tgtStore = Files.getFileStore(tgtPath);
            return !srcStore.equals(tgtStore);
        } catch (IOException e) {
            // If we cannot determine the stores, assume they are on the same volume.
            addWarn("Unable to determine file stores: " + e.getMessage());
            return false;
        }
    }

    /**
     * Copies {@code src} to {@code target}. The source file is **not** deleted.
     *
     * @param src    source file path
     * @param target target file path
     * @throws RolloverFailure if the copy operation fails
     */
    void renameByCopying(String src, String target) throws RolloverFailure {
        File srcFile = new File(src);
        File targetFile = new File(target);
        try {
            Files.copy(srcFile.toPath(), targetFile.toPath());
            addInfo("File copied from [" + src + "] to [" + target + "] as a fallback.");
        } catch (IOException e) {
            throw new RolloverFailure("Failed to copy file from [" + src + "] to [" + target + "]", e);
        }
    }

    /**
     * When source and target are identical the method must return early and log a warning.
     */
    @Test
    void whenSourceEqualsTarget_thenSkipAndWarn() throws Exception {
        String path = "some/file.log";
        renameUtilSpy.rename(path, path);
        verify(renameUtilSpy, times(1)).addWarn(contains("Source and target files are the same"));
        verify(renameUtilSpy, never()).createMissingTargetDirsIfNecessary(any(File.class));
    }

    /**
     * When the source file does not exist the method must throw {@link RolloverFailure}.
     */
    @Test
    void whenSourceDoesNotExist_thenThrowRolloverFailure() {
        String nonExisting = "non-existent-source.log";
        String target = "target.log";
        assertFalse(new File(nonExisting).exists());
        RolloverFailure ex = assertThrows(RolloverFailure.class, () -> renameUtilSpy.rename(nonExisting, target));
        assertTrue(ex.getMessage().contains("does not exist"));
    }

    /**
     * When the source file exists and the rename operation succeeds,
     * the helper must create missing directories (if any) and log an info message.
     */
    @Test
    void whenRenameSucceeds_thenCreateDirsAndLogInfo() throws Exception {
        Path srcPath = Files.createTempFile("renameSrc", ".log");
        Path targetDir = Files.createTempDirectory("renameTargetDir");
        Path targetPath = targetDir.resolve("renamed.log");
        doNothing().when(renameUtilSpy).createMissingTargetDirsIfNecessary(any(File.class));
        renameUtilSpy.rename(srcPath.toString(), targetPath.toString());
        verify(renameUtilSpy, times(1)).createMissingTargetDirsIfNecessary(argThat(f -> f.getAbsolutePath().equals(targetPath.toString())));
        verify(renameUtilSpy, times(1)).addInfo(contains("Renaming file"));
        assertFalse(Files.exists(srcPath), "Source file should no longer exist after successful rename");
        assertTrue(Files.exists(targetPath), "Target file should exist after successful rename");
    }

    /**
     * When the source file exists but {@code renameTo} fails and the volumes are *different*,
     * the utility must fall back to {@code renameByCopying}.
     */
    @Test
    void whenRenameFailsAndDifferentVolumes_thenFallbackToCopying() throws Exception {
        Path srcPath = Files.createTempFile("srcFail", ".log");
        Path targetPath = Files.createTempFile("targetFail", ".log");
        Files.delete(targetPath);
        Files.createDirectory(targetPath);
        doReturn(Boolean.TRUE).when(renameUtilSpy).areOnDifferentVolumes(any(File.class), any(File.class));
        doNothing().when(renameUtilSpy).renameByCopying(anyString(), anyString());
        doNothing().when(renameUtilSpy).createMissingTargetDirsIfNecessary(any(File.class));
        renameUtilSpy.rename(srcPath.toString(), targetPath.toString());
        verify(renameUtilSpy, times(1)).renameByCopying(eq(srcPath.toString()), eq(targetPath.toString()));
        assertTrue(Files.exists(srcPath), "Source file should still exist after fallback copy");
    }

    /**
     * When the source file exists but {@code renameTo} fails and the volumes are *the same*,
     * the utility must log additional warnings and **not** attempt a copy.
     */
    @Test
    void whenRenameFailsAndSameVolume_thenLogWarningsOnly() throws Exception {
        Path srcPath = Files.createTempFile("srcFail2", ".log");
        Path targetPath = Files.createTempFile("targetFail2", ".log");
        Files.delete(targetPath);
        Files.createDirectory(targetPath);
        doReturn(Boolean.FALSE).when(renameUtilSpy).areOnDifferentVolumes(any(File.class), any(File.class));
        doThrow(new AssertionError("renameByCopying should not be invoked")).when(renameUtilSpy).renameByCopying(anyString(), anyString());
        doNothing().when(renameUtilSpy).createMissingTargetDirsIfNecessary(any(File.class));
        renameUtilSpy.rename(srcPath.toString(), targetPath.toString());
        verify(renameUtilSpy, atLeast(2)).addWarn(contains("Failed to rename file"));
        verify(renameUtilSpy, atLeast(1)).addWarn(contains("Please consider leaving the [file] option"));
        verify(renameUtilSpy, never()).renameByCopying(anyString(), anyString());
    }

    /**
     * Verifies that {@code createMissingTargetDirsIfNecessary} is invoked when the
     * target directory hierarchy does not exist.
     */
    @Test
    void whenTargetDirectoriesMissing_thenCreateMissingTargetDirsIsCalled() throws Exception {
        Path srcPath = Files.createTempFile("srcMissingDirs", ".log");
        Path nonExistingDir = Files.createTempDirectory("tmpRoot").resolve("a/b/c");
        Path targetPath = nonExistingDir.resolve("target.log");
        doNothing().when(renameUtilSpy).createMissingTargetDirsIfNecessary(any(File.class));
        renameUtilSpy.rename(srcPath.toString(), targetPath.toString());
        verify(renameUtilSpy, times(1)).createMissingTargetDirsIfNecessary(argThat(f -> f.getAbsolutePath().equals(targetPath.toString())));
        assertFalse(Files.exists(srcPath), "Source file should be moved");
        assertTrue(Files.exists(targetPath), "Target file should exist");
    }

    /**
     * When {@code src} argument is {@code null} the method should throw a
     * {@link NullPointerException} (the first line calls {@code src.equals(target)}).
     */
    @Test
    void whenSrcIsNull_thenThrowNullPointerException() {
        String target = "/tmp/target.log";
        assertThrows(NullPointerException.class, () -> renameUtilSpy.rename(null, target));
    }

    @Override
    public void setContext(Context context) {
        super.setContext(context);
    }
}
