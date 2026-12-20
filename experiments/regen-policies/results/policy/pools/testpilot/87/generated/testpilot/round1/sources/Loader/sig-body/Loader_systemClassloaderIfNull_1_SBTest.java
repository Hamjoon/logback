package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Loader#systemClassloaderIfNull(ClassLoader)}.
 */
public class Loader_systemClassloaderIfNull_1_SBTest {

    @Test
    public void testSystemClassloaderIfNull() {
        // Case 1: input is null -> should return the system class loader
        ClassLoader resultWhenNull = Loader.systemClassloaderIfNull(null);
        assertSame("When the argument is null, the system class loader must be returned",
                ClassLoader.getSystemClassLoader(), resultWhenNull);

        // Case 2: input is a non‑null class loader -> should return the same instance
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);
        ClassLoader resultWhenNonNull = Loader.systemClassloaderIfNull(mockLoader);
        assertSame("When the argument is non‑null, the same class loader must be returned",
                mockLoader, resultWhenNonNull);
    }
}
