package ch.qos.logback.core.rolling.helper;

import org.junit.Test;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.assertFalse;

/**
 * Tests for {@link RenameUtil#areOnDifferentVolumes(File, File)}.
 *
 * The test verifies two behaviours:
 * <ul>
 *   <li>When both files reside on the same volume the method must return {@code false}.</li>
 *   <li>If an error occurs while checking (e.g. the target file does not exist), the method must also return {@code false} rather than throwing.</li>
 * </ul>
 */
public class RenameUtil_areOnDifferentVolumes_2_SDTest {

    @Test
    public void testAreOnDifferentVolumes() throws Exception {
        // -----------------------------------------------------------------
        // 1) Same‑volume case – create two temporary files in the same temp
        //    directory (which is guaranteed to be on the same file‑system).
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("logback-renameutil-test");
        File srcFile = Files.createTempFile(tempDir, "src", ".log").toFile();
        File targetFile = Files.createTempFile(tempDir, "target", ".log").toFile();

        RenameUtil renameUtil = new RenameUtil();
        boolean sameVolume = renameUtil.areOnDifferentVolumes(srcFile, targetFile);
        assertFalse("Files that are on the same volume should return false", sameVolume);

        // -----------------------------------------------------------------
        // 2) Error‑handling case – pass a file that does not exist.  The
        //    implementation catches the IOException and returns false.
        // -----------------------------------------------------------------
        File nonExistent = new File(tempDir.toFile(), "does-not-exist.log");
        boolean errorCase = renameUtil.areOnDifferentVolumes(srcFile, nonExistent);
        assertFalse("When an error occurs the method should return false", errorCase);

        // -----------------------------------------------------------------
        // Clean‑up temporary files and directory.
        // -----------------------------------------------------------------
        srcFile.delete();
        targetFile.delete();
        // nonExistent does not exist, no need to delete.
        Files.deleteIfExists(tempDir);
    }
}
