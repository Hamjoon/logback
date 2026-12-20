package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link FileUtil#copy(String, String)}.
 */
public class FileUtil_copy_4_SBTest {

    @Test
    public void testCopy() throws Exception {
        // Prepare source file with known content
        Path src = Files.createTempFile("fileutil-src-", ".txt");
        String content = "Hello Logback FileUtil copy test!";
        Files.write(src, content.getBytes(StandardCharsets.UTF_8));

        // Prepare destination path (file does not exist yet)
        Path dest = Files.createTempFile("fileutil-dest-", ".txt");
        // Delete the empty file so that copy creates it anew
        Files.deleteIfExists(dest);
        File destFile = dest.toFile();

        // Perform the copy using a FileUtil instance with a Context
        Context context = new ContextBase();
        FileUtil fileUtil = new FileUtil(context);
        fileUtil.copy(src.toString(), destFile.getAbsolutePath());

        // Verify that the destination file now exists and its content matches the source
        assertTrue("Destination file should exist after copy", destFile.exists());
        String copiedContent = new String(Files.readAllBytes(dest), StandardCharsets.UTF_8);
        assertEquals("Copied content must be identical to source content", content, copiedContent);

        // Clean up temporary files
        Files.deleteIfExists(src);
        Files.deleteIfExists(dest);
    }
}
