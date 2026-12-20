package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link FileUtil#resourceAsString(ClassLoader, String)}.
 */
public class FileUtil_resourceAsString_3_STest {

    @Test
    public void testResourceAsString() throws Exception {
        // Arrange
        String resourceName = "test/resource.txt";
        String expectedContent = "Hello, Logback!";
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        ByteArrayInputStream resourceStream = new ByteArrayInputStream(
                expectedContent.getBytes(StandardCharsets.UTF_8));

        // Mock the ClassLoader to return our stream for the given resource name
        Mockito.when(mockClassLoader.getResourceAsStream(resourceName)).thenReturn(resourceStream);

        // Act
        FileUtil fileUtil = new FileUtil(); // FileUtil instance because the method is non‑static
        String actualContent = fileUtil.resourceAsString(mockClassLoader, resourceName);

        // Assert
        assertThat("The content read from the resource must match the expected string",
                actualContent, is(expectedContent));

        // Verify that the ClassLoader was asked exactly once for the resource
        Mockito.verify(mockClassLoader, Mockito.times(1)).getResourceAsStream(resourceName);
    }
}
