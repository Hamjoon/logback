package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getTCL_5_SDTest {

    @Test
    public void testGetTCL() {
        // Preserve the original context class loader so we can restore it after the test.
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            // 1. When the thread context class loader is set (the usual case),
            // Loader.getTCL() should return exactly that loader.
            ClassLoader result = Loader.getTCL();
            assertSame("Loader.getTCL() should return the current thread's context class loader",
                       original, result);

            // 2. When the thread context class loader is explicitly set to null,
            // Loader.getTCL() should also return null (no SecurityException is expected).
            Thread.currentThread().setContextClassLoader(null);
            assertNull("Loader.getTCL() should return null when the thread context class loader is null",
                       Loader.getTCL());
        } finally {
            // Restore the original context class loader to avoid side‑effects on other tests.
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
