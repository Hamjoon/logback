package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.net.URL;

public class Loader_getResource_3_SBDTest {

    @Test
    public void testGetResource() throws Exception {
        // Arrange – a mock ClassLoader that returns a known URL for a given resource
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);
        URL expectedUrl = new URL("file:/tmp/dummy.txt");
        Mockito.when(mockLoader.getResource("dummy.txt")).thenReturn(expectedUrl);

        // Act – successful lookup
        URL actualUrl = Loader.getResource("dummy.txt", mockLoader);

        // Assert – the URL returned by Loader matches the stubbed one
        assertEquals("Loader should return the URL provided by the ClassLoader", expectedUrl, actualUrl);

        // Arrange – configure the mock to throw an exception for another resource
        Mockito.when(mockLoader.getResource("bad.txt")).thenThrow(new RuntimeException("boom"));

        // Act – lookup that triggers an exception inside Loader
        URL nullUrl = Loader.getResource("bad.txt", mockLoader);

        // Assert – Loader should swallow the exception and return null
        assertNull("Loader should return null when the ClassLoader throws", nullUrl);
    }
}
