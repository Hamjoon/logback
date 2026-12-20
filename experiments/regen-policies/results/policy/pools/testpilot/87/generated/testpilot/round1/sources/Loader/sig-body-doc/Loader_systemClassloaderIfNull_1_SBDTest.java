package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_systemClassloaderIfNull_1_SBDTest {

    @Test
    public void testSystemClassloaderIfNull() {
        // Case 1: null argument should yield the system class loader
        ClassLoader fromNull = Loader.systemClassloaderIfNull(null);
        assertSame("When null is supplied, the system class loader must be returned",
                ClassLoader.getSystemClassLoader(), fromNull);

        // Case 2: non‑null argument should be returned unchanged
        ClassLoader customLoader = this.getClass().getClassLoader();
        ClassLoader fromCustom = Loader.systemClassloaderIfNull(customLoader);
        assertSame("When a non‑null loader is supplied, the same instance must be returned",
                customLoader, fromCustom);
    }
}
