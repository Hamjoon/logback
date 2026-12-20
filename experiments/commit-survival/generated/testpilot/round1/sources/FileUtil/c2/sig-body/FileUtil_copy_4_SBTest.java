package ch.qos.logback.core.util;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class FileUtil_copy_4_SBTest {

    @Test
    public void testCopy() throws IOException {
        // ----- Setup: create a temporary source file with known content -----
        File srcFile = File.createTempFile("src", ".txt");
        srcFile.deleteOnExit();
        String content = "Logback test content – 1234567890";
        try (FileWriter writer = new FileWriter(srcFile)) {
            writer.write(content);
        }

        // ----- Destination file (does not exist yet) -----
        File destFile = File.createTempFile("dest", ".txt");
        // we want an empty file to be overwritten, so delete it now
        destFile.delete();
        destFile.deleteOnExit();

        // ----- Create FileUtil instance and set a dummy context (required for addError) -----
        FileUtil fileUtil = new FileUtil();
        fileUtil.setContext(new ContextBase());

        // ----- Exercise: copy the source file to the destination -----
        try {
            fileUtil.copy(srcFile.getAbsolutePath(), destFile.getAbsolutePath());
        } catch (RolloverFailure rf) {
            fail("Copy threw unexpected RolloverFailure: " + rf.getMessage());
        }

        // ----- Verify: destination file now exists and has identical content -----
        assertTrue("Destination file should exist after copy", destFile.exists());
        byte[] srcBytes = Files.readAllBytes(srcFile.toPath());
        byte[] destBytes = Files.readAllBytes(destFile.toPath());
        assertArrayEquals("File contents must be identical after copy", srcBytes, destBytes);

        // ----- Negative scenario: copying a non‑existent source should raise RolloverFailure -----
        File nonExistent = new File(srcFile.getParentFile(), "does-not-exist-" + System.nanoTime());
        assertFalse("The source file must not exist for the negative test", nonExistent.exists());

        try {
            fileUtil.copy(nonExistent.getAbsolutePath(), destFile.getAbsolutePath());
            fail("Expected RolloverFailure when copying a non‑existent source file");
        } catch (RolloverFailure expected) {
            // Expected path – optionally verify the message contains the source path
            assertTrue("Exception message should contain source path",
                    expected.getMessage().contains(nonExistent.getAbsolutePath()));
        }
    }
}
