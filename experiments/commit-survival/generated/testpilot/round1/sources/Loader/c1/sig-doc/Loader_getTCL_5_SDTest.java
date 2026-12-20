package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getTCL_5_SDTest {

    @Test
    public void testGetTCL() {
        // The expected value is the current thread's context class loader.
        ClassLoader expected = Thread.currentThread().getContextClassLoader();

        // Invoke the method under test.
        ClassLoader actual = Loader.getTCL();

        // Verify that the method returns exactly the thread context class loader.
        assertSame("Loader.getTCL() should return the thread context class loader", expected, actual);
    }
}
