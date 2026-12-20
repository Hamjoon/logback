package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class RenameUtil_areOnDifferentVolumes_2_SBTest {

    @Test
    public void testAreOnDifferentVolumes() throws Exception {
        // create a temporary source file (must exist)
        Path srcPath = Files.createTempFile("src", ".log");
        File srcFile = srcPath.toFile();

        // create a temporary directory that will act as the base for the target file
        Path baseDir = Files.createTempDirectory("baseDir");

        // target file whose immediate parent directory does NOT exist
        File targetFile = new File(baseDir.toFile(), "nonexistentParent/target.log");
        // ensure the parent directory really does not exist
        File parentOfTarget = targetFile.getAbsoluteFile().getParentFile();
        assertFalse("Parent directory should not exist before the test", parentOfTarget.exists());

        // instantiate RenameUtil (it extends ContextAwareBase, no special setup required)
        RenameUtil renameUtil = new RenameUtil();

        // invoke the method under test
        Boolean result = renameUtil.areOnDifferentVolumes(srcFile, targetFile);

        // According to the implementation, when the parent of the target does not exist,
        // the method should log a warning and return null.
        assertNull("Method should return null when target's parent directory does not exist", result);
    }
}
