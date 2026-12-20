package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_systemClassloaderIfNull_1_SDTest {

    @Test
    public void testSystemClassloaderIfNull() {
        // Case 1: null argument should return the system class loader
        ClassLoader systemLoader = ClassLoader.getSystemClassLoader();
        ClassLoader resultWhenNull = Loader.systemClassloaderIfNull(null);
        assertNotNull("Result should not be null when input is null", resultWhenNull);
        assertSame("When input is null, the system class loader must be returned", systemLoader, resultWhenNull);

        // Case 2: non‑null argument should be returned unchanged
        ClassLoader customLoader = new ClassLoader() {
            // No additional behavior needed for the test
        };
        ClassLoader resultWhenNonNull = Loader.systemClassloaderIfNull(customLoader);
        assertSame("When input is non‑null, the same instance must be returned", customLoader, resultWhenNonNull);
    }
}
