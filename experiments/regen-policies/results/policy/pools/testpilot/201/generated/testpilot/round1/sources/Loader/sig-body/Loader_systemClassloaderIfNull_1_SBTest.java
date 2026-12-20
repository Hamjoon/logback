package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class Loader_systemClassloaderIfNull_1_SBTest {

    @Test
    public void testSystemClassloaderIfNull() {
        // Case 1: input ClassLoader is null -> should return the system class loader
        ClassLoader resultWhenNull = Loader.systemClassloaderIfNull(null);
        assertNotNull("Result should not be null when input is null", resultWhenNull);
        assertSame("Should return the system class loader when input is null",
                ClassLoader.getSystemClassLoader(),
                resultWhenNull);

        // Case 2: input ClassLoader is non‑null -> should return the same instance
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);
        ClassLoader resultWhenNonNull = Loader.systemClassloaderIfNull(mockLoader);
        assertSame("Should return the provided ClassLoader when it is not null",
                mockLoader,
                resultWhenNonNull);
    }
}
