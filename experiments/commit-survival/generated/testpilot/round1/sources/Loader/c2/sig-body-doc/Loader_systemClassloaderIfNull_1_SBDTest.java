package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import java.net.URL;
import java.net.URLClassLoader;

public class Loader_systemClassloaderIfNull_1_SBDTest {

    @Test
    public void testSystemClassloaderIfNull() {
        // Case 1: null argument should return the system class loader
        ClassLoader systemCl = ClassLoader.getSystemClassLoader();
        ClassLoader resultWhenNull = Loader.systemClassloaderIfNull(null);
        assertSame("When null is passed, the system class loader should be returned", systemCl, resultWhenNull);

        // Case 2: non‑null argument should be returned unchanged
        URL[] emptyUrls = new URL[0];
        ClassLoader customCl = new URLClassLoader(emptyUrls, null);
        ClassLoader resultWhenNonNull = Loader.systemClassloaderIfNull(customCl);
        assertSame("When a non‑null class loader is passed, it should be returned unchanged", customCl, resultWhenNonNull);
    }
}
