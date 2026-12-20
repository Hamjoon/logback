package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_systemClassloaderIfNull_1_STest {

    @Test
    public void testSystemClassloaderIfNull() {
        // When the argument is null, the method should return the system class loader.
        ClassLoader systemCl = ClassLoader.getSystemClassLoader();
        ClassLoader resultWhenNull = Loader.systemClassloaderIfNull(null);
        assertNotNull("Result should not be null when input is null", resultWhenNull);
        assertSame("Should return the system class loader when input is null", systemCl, resultWhenNull);

        // When a non‑null class loader is supplied, the same instance should be returned.
        ClassLoader customCl = new ClassLoader() {
            // anonymous subclass just for testing
        };
        ClassLoader resultWhenNonNull = Loader.systemClassloaderIfNull(customCl);
        assertSame("Should return the original class loader when it is not null", customCl, resultWhenNonNull);
    }
}
