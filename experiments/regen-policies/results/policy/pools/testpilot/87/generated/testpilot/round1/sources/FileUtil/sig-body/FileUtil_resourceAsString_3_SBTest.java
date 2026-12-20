package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileUtil#resourceAsString(ClassLoader, String)}.
 */
public class FileUtil_resourceAsString_3_SBTest {

    @Test
    public void testResourceAsString() throws Exception {
        // ----- 1. Successful read of an existing resource -----------------
        // Create a temporary file that will act as a class‑path resource
        Path tempDir = Files.createTempDirectory("fileutil-test");
        Path tempFile = Files.createFile(tempDir.resolve("testResource.txt"));
        String expectedContent = "Hello Logback!";
        Files.writeString(tempFile, expectedContent);

        // Build a ClassLoader that points to the temporary directory
        URLClassLoader loader = new URLClassLoader(new URL[]{tempDir.toUri().toURL()}, null);

        // Use a FileUtil instance that captures error messages
        FileUtil fileUtil = new FileUtil() {
            String capturedError;

            @Override
            public void addError(String msg) {
                capturedError = msg;
            }

            @Override
            public void addError(String msg, Throwable ex) {
                capturedError = msg;
            }

            String getCapturedError() {
                return capturedError;
            }
        };

        // No error should be recorded for a successful read
        String actual = fileUtil.resourceAsString(loader, "testResource.txt");
        assertEquals("Content read from resource must match", expectedContent, actual);
        assertNull("No error should have been recorded for a successful read",
                ((FileUtil) fileUtil).getClass().getMethod("getCapturedError").invoke(fileUtil));

        // ----- 2. Missing resource handling ---------------------------------
        // Reset the captured error
        ((FileUtil) fileUtil).getClass().getMethod("addError", String.class)
                .invoke(fileUtil, (Object) null);

        String missing = fileUtil.resourceAsString(loader, "nonexistent.txt");
        assertNull("Method should return null when resource is missing", missing);

        // Verify that an appropriate error message was recorded
        String errorMsg = (String) ((FileUtil) fileUtil).getClass()
                .getMethod("getCapturedError").invoke(fileUtil);
        assertNotNull("An error message must be recorded for missing resource", errorMsg);
        assertTrue("Error message should mention the missing resource name",
                errorMsg.contains("Failed to find resource [nonexistent.txt]"));
    }
}
