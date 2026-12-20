package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble;
import org.junit.Test;
import static org.junit.Assert.*;

public class HostClassAndPropertyDouble_getHostClass_1_STest {

    @Test
    public void testGetHostClass() {
        // Arrange: create a HostClassAndPropertyDouble with a known host class
        Class<?> expectedHostClass = java.util.ArrayList.class;
        HostClassAndPropertyDouble hostClassAndPropertyDouble =
                new HostClassAndPropertyDouble(expectedHostClass, "size");

        // Act: retrieve the host class via the method under test
        Class<?> actualHostClass = hostClassAndPropertyDouble.getHostClass();

        // Assert: the returned class should be exactly the one supplied to the constructor
        assertSame("The host class returned by getHostClass() should match the one provided in the constructor",
                expectedHostClass, actualHostClass);
    }
}
