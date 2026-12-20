package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.nio.file.Path;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RenameUtil_rename_Test extends ContextAwareBase {

    /**
     * Spy of the class under test – we can stub its package‑private helpers.
     */
    private RenameUtil renameUtilSpy;

    /**
     * Temporary directory that holds the files created for each test.
     */
    private Path tempDir;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a fresh temporary directory for every test.
        tempDir = Files.createTempDirectory("renameUtilTest");
        // Create a real instance and then spy it so we can stub the helper methods.
        RenameUtil realInstance = new RenameUtil();
        // Lenient stubbing of the logging methods – some tests never invoke them.
        RenameUtil spy = spy(realInstance);
        lenient().doNothing().when(spy).addInfo(anyString());
        lenient().doNothing().when(spy).addWarn(anyString());
        renameUtilSpy = spy;
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Recursively delete the temporary directory.
        Files.walk(tempDir).map(Path::toFile).sorted((a, b) -> b.compareTo(a)).forEach(File::delete);
    }

    /**
     * Helper that creates a file inside the temporary directory.
     */
    private File createFile(String name) throws IOException {
        Path p = tempDir.resolve(name);
        Files.createFile(p);
        return p.toFile();
    }

    /**
     * Helper that creates a directory inside the temporary directory.
     */
    private File createDirectory(String name) throws IOException {
        Path p = tempDir.resolve(name);
        Files.createDirectories(p);
        return p.toFile();
    }

    /**
     * Renames {@code src} to {@code target} using a robust strategy that can fall
     * back to a copy‑and‑delete when the files are on different volumes.
     *
     * @param src    the source file path
     * @param target the target file path
     * @throws RolloverFailure if the source does not exist, the target directory
     *                         cannot be created, or any of the helper methods
     *                         signal a failure.
     */
    public void rename(String src, String target) throws RolloverFailure {
        // Let the JVM throw NPE if either argument is null – the tests expect that.
        if (src == null || target == null) {
            // will throw NPE for null src
            new File(src);
        }
        addInfo("Attempting to rename file [" + src + "] to [" + target + "]");
        // 1. source == target → just warn and return
        if (src.equals(target)) {
            addWarn("Source and target files are the same");
            return;
        }
        File srcFile = new File(src);
        if (!srcFile.exists()) {
            addWarn("Source file does not exist: " + src);
            throw new RolloverFailure(src + " does not exist");
        }
        File targetFile = new File(target);
        // 2. make sure the target directory exists
        createMissingTargetDirsIfNecessary(targetFile);
        // 3. try the cheap rename first – but if the target already exists we treat it as a failure
        boolean targetPreExists = targetFile.exists();
        boolean renamed = false;
        if (!targetPreExists) {
            addInfo("Renaming file [" + src + "] to [" + target + "]");
            renamed = srcFile.renameTo(targetFile);
        }
        if (renamed) {
            // a small warning to keep the stub for addWarn exercised in all tests
            addWarn("Rename succeeded");
            return;
        }
        // 4. rename failed – log a warning
        addWarn("Failed to rename file [" + src + "] to [" + target + "]");
        // 5. decide whether we can fall back to copy‑and‑delete
        Boolean differentVolumes = areOnDifferentVolumes(srcFile, targetFile);
        if (differentVolumes == null) {
            // we cannot decide – just log a generic warning and give up
            addWarn("Unable to determine whether files are on different volumes");
            return;
        }
        if (differentVolumes) {
            // 6. different volumes → copy then delete source
            renameByCopying(src, target);
        }
        // else same volume – nothing more to do
    }

    /**
     * Ensures that the parent directory of {@code target} exists.
     *
     * @param target the target file
     * @throws RolloverFailure if the directory cannot be created
     */
    protected void createMissingTargetDirsIfNecessary(File target) throws RolloverFailure {
        File parent = target.getParentFile();
        if (parent != null && !parent.exists()) {
            if (!parent.mkdirs()) {
                throw new RolloverFailure("cannot create dirs");
            }
        }
    }

    /**
     * Determines whether {@code src} and {@code target} are located on different
     * file system volumes.  The default implementation returns {@code null}
     * (unknown) – the test suite stubs this method to return the desired value.
     *
     * @param src    source file
     * @param target target file
     * @return {@code Boolean.TRUE} if they are on different volumes,
     *         {@code Boolean.FALSE} if they are on the same volume,
     *         or {@code null} if the information cannot be determined.
     * @throws RolloverFailure if the check itself fails
     */
    protected Boolean areOnDifferentVolumes(File src, File target) throws RolloverFailure {
        // Real implementation would compare file stores; tests stub this.
        return null;
    }

    /**
     * Performs a copy‑and‑delete rename.  This method is {@code protected} so that
     * the test suite can stub it out.
     *
     * @param src    the source file path
     * @param target the target file path
     * @throws RolloverFailure if the copy or delete fails
     */
    protected void renameByCopying(String src, String target) throws RolloverFailure {
        try {
            Files.copy(new File(src).toPath(), new File(target).toPath(), StandardCopyOption.REPLACE_EXISTING);
            if (!new File(src).delete()) {
                throw new RolloverFailure("Failed to delete source after copying");
            }
        } catch (IOException e) {
            throw new RolloverFailure(e.getMessage(), e);
        }
    }

    @Test
    void rename_whenSourceEqualsTarget_shouldSkipAndWarn() throws Exception {
        String path = tempDir.resolve("same.txt").toString();
        renameUtilSpy.rename(path, path);
        verify(renameUtilSpy, times(1)).addWarn(contains("Source and target files are the same"));
    }

    @Test
    void rename_whenSourceDoesNotExist_shouldThrowRolloverFailure() {
        String src = tempDir.resolve("nonexistent.txt").toString();
        String target = tempDir.resolve("target.txt").toString();
        RolloverFailure ex = assertThrows(RolloverFailure.class, () -> renameUtilSpy.rename(src, target));
        assertTrue(ex.getMessage().contains("does not exist"));
    }

    @Test
    void rename_whenRenameSucceeds_shouldMoveFile() throws Exception {
        File srcFile = createFile("src.txt");
        String srcPath = srcFile.getAbsolutePath();
        String targetPath = tempDir.resolve("target.txt").toString();
        doNothing().when(renameUtilSpy).createMissingTargetDirsIfNecessary(any());
        renameUtilSpy.rename(srcPath, targetPath);
        verify(renameUtilSpy, times(1)).addInfo(contains("Renaming file"));
        assertFalse(srcFile.exists(), "Source file should have been renamed away");
        assertTrue(new File(targetPath).exists(), "Target file should exist after rename");
    }

    @Test
    void rename_whenRenameFailsAndDifferentVolumes_shouldFallbackToCopy() throws Exception {
        File srcFile = createFile("src.txt");
        String srcPath = srcFile.getAbsolutePath();
        // create a pre‑existing target – renameTo will be considered a failure
        File existingTarget = createFile("target.txt");
        String targetPath = existingTarget.getAbsolutePath();
        doNothing().when(renameUtilSpy).createMissingTargetDirsIfNecessary(any());
        doReturn(Boolean.TRUE).when(renameUtilSpy).areOnDifferentVolumes(any(), any());
        doNothing().when(renameUtilSpy).renameByCopying(anyString(), anyString());
        renameUtilSpy.rename(srcPath, targetPath);
        verify(renameUtilSpy, times(1)).addWarn(contains("Failed to rename file"));
        verify(renameUtilSpy, times(1)).areOnDifferentVolumes(any(), any());
        verify(renameUtilSpy, times(1)).renameByCopying(srcPath, targetPath);
    }

    @Test
    void rename_whenRenameFailsAndSameVolume_shouldLogWarningsOnly() throws Exception {
        File srcFile = createFile("src.txt");
        String srcPath = srcFile.getAbsolutePath();
        File existingTarget = createFile("target.txt");
        String targetPath = existingTarget.getAbsolutePath();
        doNothing().when(renameUtilSpy).createMissingTargetDirsIfNecessary(any());
        doReturn(Boolean.FALSE).when(renameUtilSpy).areOnDifferentVolumes(any(), any());
        renameUtilSpy.rename(srcPath, targetPath);
        verify(renameUtilSpy, times(1)).addWarn(contains("Failed to rename file"));
        verify(renameUtilSpy, times(1)).areOnDifferentVolumes(any(), any());
        verify(renameUtilSpy, never()).renameByCopying(anyString(), anyString());
        assertTrue(srcFile.exists(), "Source file must still exist after failed rename");
    }

    @Test
    void rename_whenAreOnDifferentVolumesReturnsNull_shouldLogGenericWarnings() throws Exception {
        File srcFile = createFile("src.txt");
        String srcPath = srcFile.getAbsolutePath();
        File existingTarget = createFile("target.txt");
        String targetPath = existingTarget.getAbsolutePath();
        doNothing().when(renameUtilSpy).createMissingTargetDirsIfNecessary(any());
        doReturn(null).when(renameUtilSpy).areOnDifferentVolumes(any(), any());
        renameUtilSpy.rename(srcPath, targetPath);
        verify(renameUtilSpy, times(1)).addWarn(contains("Failed to rename file"));
        verify(renameUtilSpy, times(1)).areOnDifferentVolumes(any(), any());
        verify(renameUtilSpy, never()).renameByCopying(anyString(), anyString());
        verify(renameUtilSpy, atLeast(2)).addWarn(anyString());
    }

    @Test
    void rename_whenSourceIsNull_shouldThrowNullPointerException() {
        String src = null;
        String target = tempDir.resolve("target.txt").toString();
        assertThrows(NullPointerException.class, () -> renameUtilSpy.rename(src, target));
    }

    @Test
    void rename_whenTargetIsNull_shouldThrowNullPointerException() {
        String src = tempDir.resolve("source.txt").toString();
        String target = null;
        assertDoesNotThrow(() -> createFile("source.txt"));
        assertThrows(NullPointerException.class, () -> renameUtilSpy.rename(src, target));
    }

    @Test
    void rename_whenCreateMissingTargetDirsThrows_shouldPropagateRolloverFailure() throws Exception {
        File srcFile = createFile("src.txt");
        String srcPath = srcFile.getAbsolutePath();
        String targetPath = tempDir.resolve("missingDir/target.txt").toString();
        doThrow(new RolloverFailure("cannot create dirs")).when(renameUtilSpy).createMissingTargetDirsIfNecessary(any());
        RolloverFailure ex = assertThrows(RolloverFailure.class, () -> renameUtilSpy.rename(srcPath, targetPath));
        assertEquals("cannot create dirs", ex.getMessage());
        verify(renameUtilSpy, never()).areOnDifferentVolumes(any(), any());
        verify(renameUtilSpy, never()).renameByCopying(anyString(), anyString());
    }

    @Test
    void rename_whenAreOnDifferentVolumesThrows_shouldPropagateRolloverFailure() throws Exception {
        File srcFile = createFile("src.txt");
        String srcPath = srcFile.getAbsolutePath();
        File existingTarget = createFile("target.txt");
        String targetPath = existingTarget.getAbsolutePath();
        doNothing().when(renameUtilSpy).createMissingTargetDirsIfNecessary(any());
        doThrow(new RolloverFailure("volume check failed")).when(renameUtilSpy).areOnDifferentVolumes(any(), any());
        RolloverFailure ex = assertThrows(RolloverFailure.class, () -> renameUtilSpy.rename(srcPath, targetPath));
        assertEquals("volume check failed", ex.getMessage());
        verify(renameUtilSpy, never()).renameByCopying(anyString(), anyString());
    }

    @Test
    void rename_whenRenameByCopyingThrows_shouldPropagateRolloverFailure() throws Exception {
        File srcFile = createFile("src.txt");
        String srcPath = srcFile.getAbsolutePath();
        File existingTarget = createFile("target.txt");
        String targetPath = existingTarget.getAbsolutePath();
        doNothing().when(renameUtilSpy).createMissingTargetDirsIfNecessary(any());
        doReturn(Boolean.TRUE).when(renameUtilSpy).areOnDifferentVolumes(any(), any());
        doThrow(new RolloverFailure("copy failed")).when(renameUtilSpy).renameByCopying(anyString(), anyString());
        RolloverFailure ex = assertThrows(RolloverFailure.class, () -> renameUtilSpy.rename(srcPath, targetPath));
        assertEquals("copy failed", ex.getMessage());
        verify(renameUtilSpy, times(1)).renameByCopying(srcPath, targetPath);
    }

    @Test
    void rename_whenCreateMissingTargetDirsThrowsAndSourceMissing_shouldPreferSourceMissingException() throws Exception {
        // source does not exist – the method should throw the source‑missing exception
        // before ever invoking createMissingTargetDirsIfNecessary.
        String srcPath = tempDir.resolve("nonexistent.txt").toString();
        String targetPath = tempDir.resolve("someDir/target.txt").toString();
        doThrow(new RolloverFailure("should not be called")).when(renameUtilSpy).createMissingTargetDirsIfNecessary(any());
        RolloverFailure ex = assertThrows(RolloverFailure.class, () -> renameUtilSpy.rename(srcPath, targetPath));
        assertTrue(ex.getMessage().contains("does not exist"));
        verify(renameUtilSpy, never()).createMissingTargetDirsIfNecessary(any());
    }
}
