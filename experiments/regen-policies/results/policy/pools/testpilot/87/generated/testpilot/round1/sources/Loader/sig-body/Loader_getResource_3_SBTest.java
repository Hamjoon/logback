package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.net.URL;

public class Loader_getResource_3_SBTest {

    @Test
    public void testGetResource() throws Exception {
        // Arrange – a mock ClassLoader that returns a known URL
        String goodResource = "some/good/resource.txt";
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);
        URL expectedUrl = new URL("file:/dummy/path/resource.txt");
        Mockito.when(mockLoader.getResource(goodResource)).thenReturn(expectedUrl);

        // Act – call the method under test
        URL actualUrl = Loader.getResource(goodResource, mockLoader);

        // Assert – the returned URL should be the one supplied by the mock
        assertSame("The URL returned should be the one provided by the ClassLoader", expectedUrl, actualUrl);

        // Arrange – make the mock throw a Throwable for a different resource name
        String badResource = "some/bad/resource.txt";
        Mockito.when(mockLoader.getResource(badResource)).thenThrow(new RuntimeException("simulated failure"));

        // Act – call the method again with the resource that triggers an exception
        URL nullUrl = Loader.getResource(badResource, mockLoader);

        // Assert – the method should swallow the exception and return null
        assertNull("When the ClassLoader throws, getResource should return null", nullUrl);
    }
}
