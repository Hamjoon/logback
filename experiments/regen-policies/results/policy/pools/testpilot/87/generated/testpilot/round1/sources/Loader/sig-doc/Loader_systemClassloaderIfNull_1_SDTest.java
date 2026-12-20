package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Loader#systemClassloaderIfNull(ClassLoader)}.
 */
public class Loader_systemClassloaderIfNull_1_SDTest {

    @Test
    public void testSystemClassloaderIfNull() {
        // Case 1: null argument should yield the system class loader
        ClassLoader resultWhenNull = Loader.systemClassloaderIfNull(null);
        assertNotNull("Result should never be null", resultWhenNull);
        assertSame("When null is supplied, the system class loader must be returned",
                ClassLoader.getSystemClassLoader(),
                resultWhenNull);

        // Case 2: non‑null argument should be returned unchanged
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);
        ClassLoader resultWhenNonNull = Loader.systemClassloaderIfNull(mockLoader);
        assertSame("When a non‑null loader is supplied, it must be returned unchanged",
                mockLoader,
                resultWhenNonNull);
    }
}
