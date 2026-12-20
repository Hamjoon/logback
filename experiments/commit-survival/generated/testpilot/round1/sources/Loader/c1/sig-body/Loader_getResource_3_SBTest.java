package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.net.URL;

public class Loader_getResource_3_SBTest {

    @Test
    public void testGetResource() {
        // 1. Successful lookup using the real class loader
        URL url = Loader.getResource("java/lang/String.class", this.getClass().getClassLoader());
        assertNotNull("Expected to find java/lang/String.class via the real class loader", url);

        // 2. Lookup of a non‑existent resource should return null
        URL missing = Loader.getResource("nonexistent/resource.xyz", this.getClass().getClassLoader());
        assertNull("Expected null for a resource that does not exist", missing);

        // 3. ClassLoader that throws an exception – Loader should swallow it and return null
        ClassLoader throwingCl = Mockito.mock(ClassLoader.class);
        Mockito.when(throwingCl.getResource(Mockito.anyString()))
               .thenThrow(new RuntimeException("simulated failure"));
        URL result = Loader.getResource("any/resource", throwingCl);
        assertNull("Expected null when the class loader throws an exception", result);
    }
}
