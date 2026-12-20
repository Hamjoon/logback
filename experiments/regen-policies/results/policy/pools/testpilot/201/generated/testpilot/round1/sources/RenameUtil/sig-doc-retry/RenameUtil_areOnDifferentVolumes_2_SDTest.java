package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.assertFalse;

/**
 * Tests for {@link RenameUtil#areOnDifferentVolumes(File, File)}.
 *
 * The test creates two temporary files in the default temporary directory,
 * which on a typical CI environment resides on the same filesystem/volume.
 * The expected result is {@code false} because the files are not on different
 * volumes. The test also verifies that no {@link RolloverFailure} is thrown.
 */
public class RenameUtil_areOnDifferentVolumes_2_SDTest {

    @Test
    public void testAreOnDifferentVolumes() throws IOException, RolloverFailure {
        // Create two temporary files; they will be placed in the same directory
        // (the system temporary directory) and therefore on the same volume.
        File srcFile = File.createTempFile("src", ".log");
        File targetFile = File.createTempFile("target", ".log");

        // Ensure the files are removed after the test runs.
        srcFile.deleteOnExit();
        targetFile.deleteOnExit();

        // Instantiate RenameUtil because areOnDifferentVolumes is an instance method.
        RenameUtil renameUtil = new RenameUtil();

        // Invoke the method under test.
        boolean differentVolumes = renameUtil.areOnDifferentVolumes(srcFile, targetFile);

        // On the same volume the method should return false.
        assertFalse("Expected files on the same volume to return false", differentVolumes);
    }
}
