package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link FileUtil#resourceAsString(ClassLoader, String)}.
 */
public class FileUtil_resourceAsString_3_STest {

    @Test
    public void testResourceAsString() throws Exception {
        // Arrange: a mock ClassLoader that returns a known InputStream for a given resource name
        String resourceName = "my/test/resource.txt";
        String expectedContent = "Line1\nLine2";

        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        Mockito.when(mockClassLoader.getResourceAsStream(resourceName))
               .thenReturn(new ByteArrayInputStream(expectedContent.getBytes(StandardCharsets.UTF_8)));

        // Act: invoke the method under test using an instance of FileUtil
        FileUtil fileUtil = new FileUtil();
        String actualContent = fileUtil.resourceAsString(mockClassLoader, resourceName);

        // Assert: the returned string matches the expected content
        assertEquals("The content read from the resource should match the expected string",
                     expectedContent, actualContent);

        // Verify that the mock was used as expected
        Mockito.verify(mockClassLoader).getResourceAsStream(resourceName);
    }
}
