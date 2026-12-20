package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.assertSame;

public class Loader_systemClassloaderIfNull_1_SBDTest {

    @Test
    public void testSystemClassloaderIfNull() {
        // When the argument is null the system class loader should be returned
        ClassLoader fromNull = Loader.systemClassloaderIfNull(null);
        assertSame(ClassLoader.getSystemClassLoader(), fromNull);

        // When a non‑null class loader is supplied it should be returned unchanged
        ClassLoader customLoader = new ClassLoader() {};
        ClassLoader fromCustom = Loader.systemClassloaderIfNull(customLoader);
        assertSame(customLoader, fromCustom);
    }
}
