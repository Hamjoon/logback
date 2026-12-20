package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class RenameUtil_rename_1_SDTest {

    @Test
    public void testRename() throws Exception {
        // Create a temporary source file with known content
        File srcFile = File.createTempFile("renameUtilSrc", ".txt");
        srcFile.deleteOnExit();
        String content = "Logback rename test content";
        try (FileWriter writer = new FileWriter(srcFile)) {
            writer.write(content);
        }

        // Define a target file path (in the same directory to avoid cross‑volume issues)
        File targetFile = new File(srcFile.getParentFile(),
                srcFile.getName() + ".renamed");
        targetFile.deleteOnExit();

        // Ensure the target does not exist before the operation
        assertFalse("Target file should not exist before rename", targetFile.exists());

        // Perform the rename operation using an instance of RenameUtil
        RenameUtil renameUtil = new RenameUtil();
        renameUtil.rename(srcFile.getAbsolutePath(), targetFile.getAbsolutePath());

        // Verify that the source file no longer exists and the target file now exists
        assertFalse("Source file should be deleted after rename", srcFile.exists());
        assertTrue("Target file should exist after rename", targetFile.exists());

        // Verify that the content was preserved
        String readBack = new String(Files.readAllBytes(targetFile.toPath()));
        assertEquals("File content should be unchanged after rename", content, readBack);
    }
}
