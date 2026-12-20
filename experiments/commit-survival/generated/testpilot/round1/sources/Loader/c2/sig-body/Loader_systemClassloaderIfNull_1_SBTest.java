package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class Loader_systemClassloaderIfNull_1_SBTest {

    @Test
    public void testSystemClassloaderIfNull() {
        // When the argument is null, the system class loader should be returned.
        ClassLoader resultWhenNull = Loader.systemClassloaderIfNull(null);
        assertSame("Expected system class loader when input is null",
                ClassLoader.getSystemClassLoader(),
                resultWhenNull);

        // When a non‑null class loader is supplied, the same instance should be returned.
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);
        ClassLoader resultWhenNonNull = Loader.systemClassloaderIfNull(mockLoader);
        assertSame("Expected the same class loader instance when input is non‑null",
                mockLoader,
                resultWhenNonNull);
    }
}
