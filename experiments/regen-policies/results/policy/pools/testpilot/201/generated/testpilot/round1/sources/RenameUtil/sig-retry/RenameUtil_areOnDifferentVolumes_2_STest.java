package ch.qos.logback.core.rolling.helper;

import org.junit.Test;

import java.io.File;
import java.nio.file.Files;

import static org.junit.Assert.assertFalse;

public class RenameUtil_areOnDifferentVolumes_2_STest {

    @Test
    public void testAreOnDifferentVolumes() throws Exception {
        // Create a temporary directory that will reside on the default file system volume.
        File tempDir = Files.createTempDirectory("logback-renameutil-test").toFile();
        tempDir.deleteOnExit();

        // Two files inside the same directory – they must be on the same volume.
        File srcFile = new File(tempDir, "src.log");
        File targetFile = new File(tempDir, "target.log");

        // Ensure the files actually exist so that canonicalisation works without surprises.
        srcFile.createNewFile();
        targetFile.createNewFile();

        // The method under test is an instance method, so we need an instance of RenameUtil.
        RenameUtil renameUtil = new RenameUtil();
        boolean differentVolumes = renameUtil.areOnDifferentVolumes(srcFile, targetFile);

        // The method should report that the files are *not* on different volumes.
        assertFalse("Files located in the same directory should be on the same volume", differentVolumes);
    }
}
