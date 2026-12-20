package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;
import java.net.URL;
import java.net.URLClassLoader;

import static org.junit.Assert.*;

public class FileUtil_resourceAsString_3_SBTest {

    @Test
    public void testResourceAsString() throws Exception {
        // ----- arrange: a temporary file that will act as a class‑path resource -----
        File tempFile = File.createTempFile("logback-test-resource", ".txt");
        tempFile.deleteOnExit();
        String expectedContent = "Hello World";
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write(expectedContent);
        }

        // ClassLoader that can locate the temporary file by its simple name
        URLClassLoader testClassLoader = new URLClassLoader(
                new URL[]{tempFile.getParentFile().toURI().toURL()}, null);

        // Mock Context required by FileUtil's constructor
        Context mockContext = Mockito.mock(Context.class);
        // Spy on FileUtil so we can verify protected addError calls
        FileUtil fileUtil = Mockito.spy(new FileUtil(mockContext));

        // ----- act & assert: successful read -----
        String actual = fileUtil.resourceAsString(testClassLoader, tempFile.getName());
        assertEquals("The content read from the resource must match the file content",
                expectedContent, actual);

        // ----- act & assert: missing resource -----
        String missing = fileUtil.resourceAsString(testClassLoader, "non-existent-resource.txt");
        assertNull("When the resource cannot be found the method must return null", missing);

        // ----- verify: an error was logged for the missing resource -----
        Mockito.verify(fileUtil).addError(Mockito.contains(
                "Failed to find resource [non-existent-resource.txt]"));
    }
}
