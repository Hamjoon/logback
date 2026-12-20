package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getTCL_5_SBDTest {

    @Test
    public void testGetTCL() {
        // Arrange: obtain the expected thread context class loader directly
        ClassLoader expected = Thread.currentThread().getContextClassLoader();

        // Act: invoke the method under test
        ClassLoader actual = Loader.getTCL();

        // Assert: the returned loader must be the same instance
        assertSame("Loader.getTCL() should return the thread context class loader", expected, actual);
    }
}
