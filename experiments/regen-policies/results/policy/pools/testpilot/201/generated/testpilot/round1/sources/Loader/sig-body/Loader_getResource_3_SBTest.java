package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.net.URL;

public class Loader_getResource_3_SBTest {

    @Test
    public void testGetResource() {
        // ----- Normal case: real class loader finds a known resource -----
        ClassLoader realCl = Thread.currentThread().getContextClassLoader();
        URL found = Loader.getResource("java/lang/Object.class", realCl);
        assertNotNull("Expected to locate java/lang/Object.class", found);
        assertThat("URL should point to Object.class", found.toString(),
                Matchers.containsString("Object.class"));

        // ----- Null case: class loader returns null for a missing resource -----
        ClassLoader nullReturningCl = Mockito.mock(ClassLoader.class);
        Mockito.when(nullReturningCl.getResource("missing/resource.txt")).thenReturn(null);
        URL missing = Loader.getResource("missing/resource.txt", nullReturningCl);
        assertNull("Expected null when class loader returns null", missing);

        // ----- Exception case: class loader throws a Throwable -----
        ClassLoader throwingCl = Mockito.mock(ClassLoader.class);
        Mockito.when(throwingCl.getResource("bad/resource")).thenThrow(new RuntimeException("boom"));
        URL exceptionResult = Loader.getResource("bad/resource", throwingCl);
        assertNull("Expected null when class loader throws an exception", exceptionResult);
    }
}
