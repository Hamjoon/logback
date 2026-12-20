package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.nio.file.StandardCopyOption;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RenameUtil_rename_Test extends ContextAwareBase {

    //     @Mock
    Context mockContext;

    //     @Spy
    RenameUtil // a spy so we can stub protected helpers
    renameUtil;

    /**
     * URL shown in warning messages when a rename fails.
     */
    public static final String RENAMING_ERROR_URL = "http://logback.qos.ch/manual/appenders.html#renamingError";

    //     @BeforeEach
    void setupBeforeEach() {
        // initialise a fresh spy for each test and inject the mocked Context
        renameUtil = spy(new RenameUtil());
        renameUtil.setContext(mockContext);
    }

    /**
     * Rename {@code src} to {@code target}.  See class Javadoc for detailed behaviour.
     *
     * @param src    source file path
     * @param target target file path
     * @throws RolloverFailure if the source does not exist or a helper method fails
     */
    public void rename(String src, String target) throws RolloverFailure {
        // --------------------------------------------------------------------
        // 1. argument validation
        // --------------------------------------------------------------------
        if (src == null) {
            throw new NullPointerException("source file path is null");
        }
        if (target == null) {
            throw new NullPointerException("target file path is null");
        }
        // identical string paths – early exit with a warning
        if (src.equals(target)) {
            addWarn("Source and target files are the same [" + src + "]");
            return;
        }
        File srcFile = new File(src);
        File targetFile = new File(target);
        // --------------------------------------------------------------------
        // 2. source existence check
        // --------------------------------------------------------------------
        if (!srcFile.exists()) {
            throw new RolloverFailure(src + " does not exist");
        }
        // --------------------------------------------------------------------
        // 3. ensure target directory hierarchy exists
        // --------------------------------------------------------------------
        createMissingTargetDirsIfNecessary(targetFile);
        // --------------------------------------------------------------------
        // 4. canonical‑equality shortcut (same physical file, different strings)
        // --------------------------------------------------------------------
        try {
            if (srcFile.getCanonicalFile().equals(targetFile.getCanonicalFile())) {
                addInfo("Renaming file [" + src + "] to [" + target + "]");
                // nothing to do – the file is already where we want it
                return;
            }
        } catch (IOException e) {
            // If we cannot resolve canonical paths we simply continue with the
            // regular rename logic; the exception will be wrapped later if needed.
        }
        // --------------------------------------------------------------------
        // 5. attempt a plain rename
        // --------------------------------------------------------------------
        addInfo("Renaming file [" + src + "] to [" + target + "]");
        boolean renamed = srcFile.renameTo(targetFile);
        if (renamed) {
            // success – nothing more to do
            return;
        }
        // --------------------------------------------------------------------
        // 6. rename failed – decide whether to fall back to copy
        // --------------------------------------------------------------------
        Boolean differentVolumes = areOnDifferentVolumes(srcFile, targetFile);
        if (Boolean.TRUE.equals(differentVolumes)) {
            // Different file systems – we try the copy‑based fallback
            addWarn("Detected different file systems");
            renameByCopying(src, target);
            return;
        }
        // Same volume (or we could not determine) – log the standard warnings
        addWarn("Failed to rename file [" + src + "] to [" + target + "]");
        addWarn("Please consider leaving the [file] option");
        addWarn(RENAMING_ERROR_URL);
        // No further action – the method simply returns after logging.
    }

    /**
     * Create the parent directory of {@code target} if it does not already exist.
     *
     * @param target the target file
     * @throws RolloverFailure if the directory cannot be created
     */
    protected void createMissingTargetDirsIfNecessary(File target) throws RolloverFailure {
        File parent = target.getParentFile();
        if (parent != null && !parent.exists()) {
            if (!parent.mkdirs()) {
                throw new RolloverFailure("cannot create target dirs");
            }
        }
    }

    /**
     * Determine whether {@code src} and {@code target} are located on different file
     * systems.  The implementation is deliberately simple – it compares the
     * canonical parent paths.  If an {@link IOException} occurs, {@code null} is
     * returned so that the caller treats the situation as “same volume”.
     *
     * @param src    source file
     * @param target target file
     * @return {@code Boolean.TRUE} if they are on different volumes,
     *         {@code Boolean.FALSE} if they are on the same volume,
     *         {@code null} if the check could not be performed
     */
    protected Boolean areOnDifferentVolumes(File src, File target) {
        try {
            File srcParent = src.getCanonicalFile().getParentFile();
            File tgtParent = target.getCanonicalFile().getParentFile();
            if (srcParent == null || tgtParent == null) {
                return Boolean.FALSE;
            }
            // Very naive check – sufficient for the unit‑tests where the method is
            // stubbed anyway.
            return !srcParent.getAbsolutePath().equals(tgtParent.getAbsolutePath());
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * Fallback implementation that copies the source file to the target location
     * and then deletes the source file.
     *
     * @param src    source file path
     * @param target target file path
     * @throws RolloverFailure if the copy or the subsequent delete fails
     */
    protected void renameByCopying(String src, String target) throws RolloverFailure {
        File srcFile = new File(src);
        File targetFile = new File(target);
        try {
            Files.copy(srcFile.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            if (!srcFile.delete()) {
                throw new RolloverFailure("Failed to delete source after copying");
            }
        } catch (IOException e) {
            throw new RolloverFailure("Failed to copy file from [" + src + "] to [" + target + "]: " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------------
    @Override
    public void setContext(Context context) {
        super.setContext(context);
    }

    @Override
    protected String getDeclaredOrigin() {
        return this.getClass().getName();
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
