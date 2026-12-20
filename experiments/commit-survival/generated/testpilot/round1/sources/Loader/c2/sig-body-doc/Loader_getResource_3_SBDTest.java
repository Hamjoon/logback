package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URL;
import java.net.MalformedURLException;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Loader_getResource_3_SBDTest {

    @Test
    public void testGetResource() throws MalformedURLException {
        // -----------------------------------------------------------------
        // 1. Normal case – a real resource that is present on the classpath.
        // -----------------------------------------------------------------
        ClassLoader systemCl = ClassLoader.getSystemClassLoader();
        URL realUrl = Loader.getResource("java/lang/String.class", systemCl);
        assertNotNull("Existing classpath resource should be found", realUrl);
        assertThat(realUrl.toString(), containsString("String.class"));

        // -----------------------------------------------------------------
        // 2. Missing resource – should return null.
        // -----------------------------------------------------------------
        URL missing = Loader.getResource("this/does/not/exist.xyz", systemCl);
        assertNull("Missing resource must yield null", missing);

        // -----------------------------------------------------------------
        // 3. ClassLoader that throws an exception – Loader must swallow it
        //    and return null.
        // -----------------------------------------------------------------
        ClassLoader faultyCl = Mockito.mock(ClassLoader.class);
        String badResource = "bad/resource.txt";
        Mockito.when(faultyCl.getResource(badResource))
               .thenThrow(new RuntimeException("simulated failure"));

        URL fromFaulty = Loader.getResource(badResource, faultyCl);
        assertNull("Exception from ClassLoader should be caught and result in null", fromFaulty);
    }
}
