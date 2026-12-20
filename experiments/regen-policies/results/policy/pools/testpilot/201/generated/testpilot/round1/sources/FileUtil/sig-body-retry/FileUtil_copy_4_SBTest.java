package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.nio.file.*;

public class FileUtil_copy_4_SBTest {

    @Test
    public void testCopy() throws Exception {
        // Prepare source file with known content
        Path src = Files.createTempFile("fileutil-src-", ".txt");
        Path dest = Files.createTempFile("fileutil-dest-", ".txt");
        // Ensure destination is empty (delete the file so copy creates a new one)
        Files.deleteIfExists(dest);
        byte[] data = "Logback test content – 1234567890".getBytes("UTF-8");
        Files.write(src, data);

        // Perform the copy using a FileUtil instance that receives a Context
        Context context = new ContextBase();
        FileUtil fileUtil = new FileUtil(context);
        fileUtil.copy(src.toString(), dest.toString());

        // Verify destination now exists and its content matches the source
        assertTrue("Destination file should exist after copy", Files.exists(dest));
        byte[] copiedData = Files.readAllBytes(dest);
        assertArrayEquals("Copied file content must be identical to source", data, copiedData);

        // Clean up temporary files
        Files.deleteIfExists(src);
        Files.deleteIfExists(dest);
    }
}
