package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_systemClassloaderIfNull_1_STest {

    @Test
    public void testSystemClassloaderIfNull() {
        // When the argument is null, the method should return the system classloader.
        ClassLoader systemClassLoader = ClassLoader.getSystemClassLoader();
        ClassLoader resultWhenNull = Loader.systemClassloaderIfNull(null);
        assertSame("Expected the system classloader to be returned when argument is null",
                systemClassLoader, resultWhenNull);

        // When a non‑null classloader is supplied, the same instance should be returned.
        ClassLoader customClassLoader = new ClassLoader() {};
        ClassLoader resultWhenNonNull = Loader.systemClassloaderIfNull(customClassLoader);
        assertSame("Expected the supplied classloader to be returned when argument is non‑null",
                customClassLoader, resultWhenNonNull);
    }
}
