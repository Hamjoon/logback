package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_systemClassloaderIfNull_1_SDTest {

    @Test
    public void testSystemClassloaderIfNull() {
        // Case 1: null argument should return the system class loader
        ClassLoader resultWhenNull = Loader.systemClassloaderIfNull(null);
        assertNotNull("Result should not be null when input is null", resultWhenNull);
        assertSame("Should return the system class loader when input is null",
                ClassLoader.getSystemClassLoader(), resultWhenNull);

        // Case 2: non‑null argument should be returned unchanged
        ClassLoader customLoader = this.getClass().getClassLoader();
        ClassLoader resultWhenNonNull = Loader.systemClassloaderIfNull(customLoader);
        assertSame("Should return the same class loader that was supplied", customLoader, resultWhenNonNull);
    }
}
