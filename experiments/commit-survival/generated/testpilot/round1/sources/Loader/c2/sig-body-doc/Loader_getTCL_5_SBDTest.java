package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Loader#getTCL()}.
 */
public class Loader_getTCL_5_SBDTest {

    @Test
    public void testGetTCL() {
        // Preserve the original context class loader so we can restore it after the test.
        ClassLoader original = Thread.currentThread().getContextClassLoader();

        // Create a distinct ClassLoader instance to use as a test double.
        ClassLoader testLoader = new ClassLoader(original) {
            // No additional behaviour needed; the identity is sufficient.
        };

        try {
            // Install the test loader as the thread context class loader.
            Thread.currentThread().setContextClassLoader(testLoader);

            // Invoke the method under test.
            ClassLoader result = Loader.getTCL();

            // Verify that the returned loader is exactly the one we set.
            assertThat("Loader.getTCL() should return the thread's context class loader",
                    result, Matchers.sameInstance(testLoader));
        } finally {
            // Restore the original context class loader to avoid side‑effects on other tests.
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
