package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;

import static org.junit.Assert.*;

public class FileUtil_resourceAsString_3_SBTest {

    @Test
    public void testResourceAsString() throws IOException {
        // ----- successful read -------------------------------------------------
        // create a temporary file that will act as the resource
        File tempFile = File.createTempFile("logback-test-resource", ".txt");
        tempFile.deleteOnExit();
        String expectedContent = "Hello Logback!";
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(expectedContent);
        }

        // mock a ClassLoader that returns the URL of the temporary file for a given name
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        URL resourceUrl = tempFile.toURI().toURL();
        Mockito.when(mockClassLoader.getResource("test-resource.txt")).thenReturn(resourceUrl);

        // mock a Context required by FileUtil's constructor
        Context mockContext = Mockito.mock(Context.class);

        // instantiate the class under test
        FileUtil fileUtil = new FileUtil(mockContext);

        // invoke the method and verify the content is read correctly
        String actualContent = fileUtil.resourceAsString(mockClassLoader, "test-resource.txt");
        assertEquals("The content read from the resource must match the expected string",
                expectedContent, actualContent);

        // ----- resource not found ------------------------------------------------
        // configure the mock to return null for a missing resource
        Mockito.when(mockClassLoader.getResource("missing-resource.txt")).thenReturn(null);

        // the method should return null when the resource cannot be located
        String missing = fileUtil.resourceAsString(mockClassLoader, "missing-resource.txt");
        assertNull("When the resource cannot be found the method must return null", missing);
    }
}
