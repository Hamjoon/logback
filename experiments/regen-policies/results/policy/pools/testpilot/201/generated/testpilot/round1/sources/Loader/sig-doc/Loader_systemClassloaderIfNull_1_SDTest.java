package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_systemClassloaderIfNull_1_SDTest {

    @Test
    public void testSystemClassloaderIfNull() {
        // When the argument is null, the method should return the system class loader.
        ClassLoader resultWhenNull = Loader.systemClassloaderIfNull(null);
        assertNotNull("Result should not be null when input is null", resultWhenNull);
        assertSame("Should return the system class loader when input is null",
                ClassLoader.getSystemClassLoader(), resultWhenNull);

        // When the argument is a non‑null class loader, the same instance should be returned.
        ClassLoader customLoader = Thread.currentThread().getContextClassLoader();
        ClassLoader resultWhenNonNull = Loader.systemClassloaderIfNull(customLoader);
        assertSame("Should return the original class loader when it is non‑null",
                customLoader, resultWhenNonNull);
    }
}
