package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class HostClassAndPropertyDouble_getHostClass_1_SBTest {

    @Test
    public void testGetHostClass() {
        // Arrange: pick a concrete class to act as the host class
        Class<?> expectedHostClass = java.util.ArrayList.class;

        // HostClassAndPropertyDouble has a constructor (Class<?>, String)
        // that stores the supplied class in the internal field accessed by getHostClass().
        HostClassAndPropertyDouble hcp = new HostClassAndPropertyDouble(expectedHostClass, "size");

        // Act: invoke the method under test
        Class<?> actualHostClass = hcp.getHostClass();

        // Assert: the returned class must be exactly the one supplied at construction time
        assertSame(
            "getHostClass should return the host class that was provided to the constructor",
            expectedHostClass,
            actualHostClass
        );
    }
}
