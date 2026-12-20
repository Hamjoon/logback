package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

/**
 * Fixed test for {@link RenameUtil#rename(String, String)}.
 * The original test failed because {@code rename} is an instance method,
 * not a static one. We now create a {@code RenameUtil} instance before invoking it.
 */
public class RenameUtil_rename_1_SDTest {

    @Test
    public void testRename() throws Exception {
        // Create a temporary source file with known content
        Path srcPath = Files.createTempFile("renameUtilTestSrc", ".txt");
        Files.write(srcPath, "logback-test-content".getBytes(StandardCharsets.UTF_8));

        // Define a target file in the same temporary directory
        Path targetPath = Files.createTempFile("renameUtilTestTarget", ".txt");
        // Delete the empty target file so that rename can create it
        Files.deleteIfExists(targetPath);
        String src = srcPath.toAbsolutePath().toString();
        String target = targetPath.toAbsolutePath().toString();

        // Ensure pre‑conditions
        assertTrue("Source file must exist before rename", new File(src).exists());
        assertFalse("Target file must not exist before rename", new File(target).exists());

        // Perform the rename operation using an instance of RenameUtil
        RenameUtil renameUtil = new RenameUtil();
        renameUtil.rename(src, target);

        // Verify that the source file has been removed and the target file now exists
        assertFalse("Source file should be removed after rename", new File(src).exists());
        assertTrue("Target file should exist after rename", new File(target).exists());

        // Verify that the content was preserved
        String content = new String(Files.readAllBytes(targetPath), StandardCharsets.UTF_8);
        assertEquals("File content must be preserved after rename", "logback-test-content", content);

        // Clean up the target file
        Files.deleteIfExists(targetPath);
    }
}
