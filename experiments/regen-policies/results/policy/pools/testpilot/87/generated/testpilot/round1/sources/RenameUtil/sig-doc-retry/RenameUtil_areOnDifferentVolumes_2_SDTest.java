package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

import static org.junit.Assert.*;

public class RenameUtil_areOnDifferentVolumes_2_SDTest {

    @Test
    public void testAreOnDifferentVolumes() throws IOException, RolloverFailure {
        // --------------------------------------------------------------------
        // 1) Two regular files that exist on the same filesystem.
        //    The method should return false because they are *not* on different volumes.
        // --------------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("renameUtilTest");
        try {
            File srcFile = new File(tempDir.toFile(), "src.txt");
            File targetFile = new File(tempDir.toFile(), "target.txt");
            assertTrue("Unable to create source file", srcFile.createNewFile());
            assertTrue("Unable to create target file", targetFile.createNewFile());

            // RenameUtil#areOnDifferentVolumes is an instance method.
            RenameUtil renameUtil = new RenameUtil();
            boolean resultSameVolume = renameUtil.areOnDifferentVolumes(srcFile, targetFile);
            assertFalse("Files on the same volume should return false", resultSameVolume);
        } finally {
            // Cleanup the temporary directory and its contents
            Files.walk(tempDir)
                 .sorted(Comparator.reverseOrder()) // delete children before the directory
                 .map(Path::toFile)
                 .forEach(File::delete);
        }

        // --------------------------------------------------------------------
        // 2) One of the files points to a non‑existent location.
        //    Files.getFileStore will throw an IOException which RenameUtil
        //    catches and treats as “could not determine”, returning false.
        // --------------------------------------------------------------------
        File existingFile = File.createTempFile("existing", ".txt");
        existingFile.deleteOnExit();

        // Construct a path that is guaranteed not to exist.
        // Using a deep, random directory under the system's temp folder.
        File nonExistentFile = new File(
                System.getProperty("java.io.tmpdir"),
                "nonexistent-dir-" + System.nanoTime() + File.separator + "missing.txt");

        RenameUtil renameUtil = new RenameUtil();
        boolean resultErrorCase = renameUtil.areOnDifferentVolumes(existingFile, nonExistentFile);
        assertFalse("When an IOException occurs the method should return false", resultErrorCase);
    }
}
