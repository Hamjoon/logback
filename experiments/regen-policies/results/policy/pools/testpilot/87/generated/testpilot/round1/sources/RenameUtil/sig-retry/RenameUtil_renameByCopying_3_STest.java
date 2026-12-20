package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class RenameUtil_renameByCopying_3_STest {

    @Test
    public void testRenameByCopying() throws IOException, RolloverFailure {
        // ----- arrange -------------------------------------------------------
        // create a temporary source file with known content
        File srcFile = File.createTempFile("renameSrc", ".txt");
        srcFile.deleteOnExit(); // safety net
        String originalContent = "Logback renameByCopying test data";
        try (FileWriter writer = new FileWriter(srcFile)) {
            writer.write(originalContent);
        }

        // define a target file in the same temporary directory (does not exist yet)
        File targetFile = new File(srcFile.getParentFile(),
                "renameTarget_" + System.nanoTime() + ".txt");
        // ensure the target does not exist before the operation
        assertFalse("Target file should not exist before rename", targetFile.exists());

        // ----- act -----------------------------------------------------------
        // RenameUtil.renameByCopying is an instance method, so we need an instance
        RenameUtil renameUtil = new RenameUtil();
        renameUtil.renameByCopying(srcFile.getAbsolutePath(),
                targetFile.getAbsolutePath());

        // ----- assert ---------------------------------------------------------
        // source file must have been removed
        assertFalse("Source file should be deleted after renameByCopying", srcFile.exists());

        // target file must now exist
        assertTrue("Target file should exist after renameByCopying", targetFile.exists());

        // content of target file must match the original content
        String copiedContent = new String(Files.readAllBytes(targetFile.toPath()), StandardCharsets.UTF_8);
        assertEquals("Content of the target file must be identical to the source",
                originalContent, copiedContent);

        // clean up the target file
        targetFile.delete();
    }
}
