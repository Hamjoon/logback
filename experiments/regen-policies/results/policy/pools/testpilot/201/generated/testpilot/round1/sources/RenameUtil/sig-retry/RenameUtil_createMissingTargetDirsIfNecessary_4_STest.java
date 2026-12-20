package ch.qos.logback.core.rolling.helper;

// ch.qos.logback.core.rolling.helper.RenameUtil
// void createMissingTargetDirsIfNecessary(File toFile) throws RolloverFailure
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * Fixed version of the test that correctly instantiates {@link RenameUtil}
 * before invoking the non‑static {@code createMissingTargetDirsIfNecessary}
 * method.
 */
public class RenameUtil_createMissingTargetDirsIfNecessary_4_STest {

    @Test
    public void testCreateMissingTargetDirsIfNecessary() throws IOException {
        // -----------------------------------------------------------------
        // 1. Normal case – the target file resides in a non‑existent nested
        //    directory hierarchy. The method should create the missing dirs.
        // -----------------------------------------------------------------
        File baseDir = Files.createTempDirectory("renameUtilTest").toFile();
        baseDir.deleteOnExit();

        File targetFile = new File(baseDir, "level1/level2/target.txt");
        assertFalse("Parent directory must not exist before the call",
                targetFile.getParentFile().exists());

        // invoke the method under test via an instance
        RenameUtil renameUtil = new RenameUtil();
        renameUtil.createMissingTargetDirsIfNecessary(targetFile);

        // verify that the missing directories have been created
        assertTrue("Parent directory should have been created",
                targetFile.getParentFile().exists());
        assertTrue("Parent directory should be a directory",
                targetFile.getParentFile().isDirectory());

        // -----------------------------------------------------------------
        // 2. Failure case – a component of the path is a regular file, so
        //    directory creation cannot succeed and a RolloverFailure must be
        //    thrown.
        // -----------------------------------------------------------------
        File obstructingFile = new File(baseDir, "obstruct");
        assertTrue("Could not create obstructing file", obstructingFile.createNewFile());
        obstructingFile.deleteOnExit();

        File impossibleTarget = new File(obstructingFile, "subdir/target.txt");
        try {
            renameUtil.createMissingTargetDirsIfNecessary(impossibleTarget);
            fail("Expected RolloverFailure because a parent component is a regular file");
        } catch (RolloverFailure e) {
            // Expected – optionally check that the message mentions the offending path
            assertThat(e.getMessage(),
                    Matchers.containsString(obstructingFile.getAbsolutePath()));
        }
    }
}
