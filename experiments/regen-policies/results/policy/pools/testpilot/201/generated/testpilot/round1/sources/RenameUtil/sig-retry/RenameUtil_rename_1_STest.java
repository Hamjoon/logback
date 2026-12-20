package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Tests for {@link RenameUtil#rename(String, String)}.
 */
public class RenameUtil_rename_1_STest {

    @Test
    public void testRename() throws Exception {
        // ----- successful rename -------------------------------------------------
        // create a temporary source file with known content
        File src = File.createTempFile("src", ".txt");
        src.deleteOnExit();
        String expectedContent = "logback-test-content";
        Files.write(src.toPath(), expectedContent.getBytes(StandardCharsets.UTF_8));

        // define the target file (in the same temporary directory)
        File target = new File(src.getParentFile(), "target.txt");
        target.deleteOnExit();

        // perform the rename operation using an instance of RenameUtil
        RenameUtil renameUtil = new RenameUtil();
        renameUtil.rename(src.getAbsolutePath(), target.getAbsolutePath());

        // verify that the source file no longer exists
        assertFalse("Source file should have been renamed (deleted)", src.exists());

        // verify that the target file now exists
        assertTrue("Target file should exist after rename", target.exists());

        // verify that the content was preserved
        String actualContent = new String(Files.readAllBytes(target.toPath()), StandardCharsets.UTF_8);
        assertEquals("File content must be preserved after rename", expectedContent, actualContent);

        // ----- failure case: source does not exist --------------------------------
        // At this point src has been moved, so attempting to rename it again must fail
        try {
            renameUtil.rename(src.getAbsolutePath(), target.getAbsolutePath());
            fail("Expected RolloverFailure when source file does not exist");
        } catch (RolloverFailure e) {
            // expected exception – test passes
            assertNotNull("Exception message should be present", e.getMessage());
        }
    }
}
