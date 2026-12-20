package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Comparator;
import java.util.stream.Stream;

/**
 * Tests for {@link FileUtil#resourceAsString(ClassLoader, String)}.
 */
public class FileUtil_resourceAsString_3_SBTest {

    @Test
    public void testResourceAsString() throws Exception {
        // 1. Create a temporary directory that will act as a class‑path root.
        Path tempDir = Files.createTempDirectory("logback-test-resources");
        try {
            // 2. Write a simple text file into that directory.
            String expected = "Hello Logback!\nSecond line.";
            Path resource = tempDir.resolve("sample.txt");
            Files.write(resource, expected.getBytes(StandardCharsets.UTF_8));

            // 3. Build a ClassLoader that loads resources from the temporary directory.
            URLClassLoader cl = new URLClassLoader(new URL[]{tempDir.toUri().toURL()}, null);

            // 4. Invoke the method under test.
            Context context = new ContextBase();          // Logback requires a Context for FileUtil
            FileUtil fileUtil = new FileUtil(context);
            String actual = fileUtil.resourceAsString(cl, "sample.txt");

            // 5. Verify that the content read matches what we wrote.
            assertEquals("The resource content should be read correctly.", expected, actual);
        } finally {
            // Clean up the temporary directory recursively.
            deleteRecursively(tempDir);
        }
    }

    /** Utility to delete a directory tree created for the test. */
    private static void deleteRecursively(Path path) throws IOException {
        if (Files.notExists(path)) {
            return;
        }
        try (Stream<Path> walk = Files.walk(path)) {
            walk.sorted(Comparator.reverseOrder())
                .forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignored) {
                        // ignore cleanup failures
                    }
                });
        }
    }
}
