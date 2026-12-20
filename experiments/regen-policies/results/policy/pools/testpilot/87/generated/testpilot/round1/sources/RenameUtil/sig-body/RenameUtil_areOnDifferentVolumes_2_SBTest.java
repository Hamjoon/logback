package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class RenameUtil_areOnDifferentVolumes_2_SBTest {

    @Test
    public void testAreOnDifferentVolumes_parentDoesNotExist_returnsNull() throws Exception {
        // Create a temporary directory that will act as the base for our test files.
        File baseDir = Files.createTempDirectory("renameUtilTest").toFile();
        baseDir.deleteOnExit();

        // Source file – it does not need to exist for the logic we are testing.
        File srcFile = new File(baseDir, "src.log");

        // Target file whose parent directory is deliberately NOT created.
        File missingParent = new File(baseDir, "missingParentDir");
        // Ensure the directory really does not exist.
        assertFalse("Parent directory should not exist before the test", missingParent.exists());

        File targetFile = new File(missingParent, "target.log");

        // Instantiate the class under test.
        RenameUtil renameUtil = new RenameUtil();

        // Invoke the method. According to the implementation, a null should be returned
        // when the parent of the target file does not exist.
        Boolean result = renameUtil.areOnDifferentVolumes(srcFile, targetFile);

        // Verify that the result is null.
        assertNull("Result should be null when target parent does not exist", result);
    }
}
