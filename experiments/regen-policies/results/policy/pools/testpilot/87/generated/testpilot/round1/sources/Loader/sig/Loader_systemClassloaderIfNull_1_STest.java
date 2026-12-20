package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link Loader#systemClassloaderIfNull(ClassLoader)}.
 */
public class Loader_systemClassloaderIfNull_1_STest {

    @Test
    public void testSystemClassloaderIfNull() {
        // Case 1: null argument should yield the system class loader
        ClassLoader systemCl = Loader.systemClassloaderIfNull(null);
        assertNotNull("The returned class loader must not be null when input is null", systemCl);
        assertSame("When input is null, the system class loader should be returned",
                ClassLoader.getSystemClassLoader(), systemCl);

        // Case 2: non‑null argument should be returned unchanged
        ClassLoader customCl = new URLClassLoader(new URL[0]);
        ClassLoader resultCl = Loader.systemClassloaderIfNull(customCl);
        assertSame("When a non‑null class loader is supplied, it must be returned unchanged",
                customCl, resultCl);
    }
}
