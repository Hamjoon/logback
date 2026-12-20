package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

/**
 * Test for {@link Loader#getTCL()}.
 */
public class Loader_getTCL_5_STest {

    @Test
    public void testGetTCL() {
        // Preserve the original thread context class loader
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            // Use a mock class loader as the new context
            ClassLoader mockLoader = Mockito.mock(ClassLoader.class);
            Thread.currentThread().setContextClassLoader(mockLoader);

            // Invoke the method under test
            ClassLoader result = Loader.getTCL();

            // Verify that the returned loader is exactly the one we set
            assertSame("Loader.getTCL should return the thread context class loader", mockLoader, result);
        } finally {
            // Restore the original class loader to avoid side‑effects for other tests
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
