package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_systemClassloaderIfNull_1_SBDTest {

    @Test
    public void testSystemClassloaderIfNull() {
        // Case 1: null argument should yield the system class loader
        ClassLoader expectedSystem = ClassLoader.getSystemClassLoader();
        ClassLoader actualFromNull = Loader.systemClassloaderIfNull(null);
        assertSame("When null is passed, the system class loader must be returned", 
                   expectedSystem, actualFromNull);

        // Case 2: non‑null argument should be returned unchanged
        ClassLoader customLoader = this.getClass().getClassLoader(); // any non‑null loader
        ClassLoader actualFromCustom = Loader.systemClassloaderIfNull(customLoader);
        assertSame("When a non‑null loader is passed, the same instance must be returned", 
                   customLoader, actualFromCustom);
    }
}
