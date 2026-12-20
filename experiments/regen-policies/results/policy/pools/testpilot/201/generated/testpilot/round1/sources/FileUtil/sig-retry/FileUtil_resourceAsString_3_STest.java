package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileUtil#resourceAsString(ClassLoader, String)}.
 */
public class FileUtil_resourceAsString_3_STest {

    @Test
    public void testResourceAsString() throws IOException {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary directory that will act as a custom class‑path root.
        Path tempDir = Files.createTempDirectory("fileutil-test-");
        // Ensure the directory is removed after the test.
        tempDir.toFile().deleteOnExit();

        // Define the resource name and its expected content.
        String resourceName = "testResource.txt";
        String expectedContent = "Hello, Logback!";

        // Write the resource file into the temporary directory.
        Path resourceFile = tempDir.resolve(resourceName);
        Files.writeString(resourceFile, expectedContent);
        resourceFile.toFile().deleteOnExit();

        // Build a ClassLoader that can load resources from the temporary directory.
        URL[] urls = new URL[] { tempDir.toUri().toURL() };
        try (URLClassLoader testClassLoader = new URLClassLoader(urls, null)) {

            // ----- Act ---------------------------------------------------------
            // resourceAsString is an instance method, so we need an instance of FileUtil.
            FileUtil fileUtil = new FileUtil();
            String actualContent = fileUtil.resourceAsString(testClassLoader, resourceName);

            // ----- Assert ------------------------------------------------------
            assertNotNull("Returned string should not be null", actualContent);
            assertEquals("Content read from resource does not match expected",
                         expectedContent, actualContent);
        }
    }
}
