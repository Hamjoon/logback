package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getTCL_5_SDTest {

    @Test
    public void testGetTCL() {
        // Arrange: obtain the expected thread context class loader directly
        ClassLoader expected = Thread.currentThread().getContextClassLoader();

        // Act: invoke the method under test
        ClassLoader actual = Loader.getTCL();

        // Assert: the method should never return null on a modern JDK
        assertNotNull("Loader.getTCL() returned null, but a TCCL should be present", actual);
        // Assert: the returned loader must be the same instance as the thread's context loader
        assertSame("Loader.getTCL() did not return the thread context class loader", expected, actual);
    }
}
