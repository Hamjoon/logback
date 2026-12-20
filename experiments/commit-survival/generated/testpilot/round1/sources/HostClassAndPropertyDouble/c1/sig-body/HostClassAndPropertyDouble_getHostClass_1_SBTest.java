package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble;
import org.junit.Test;
import static org.junit.Assert.*;

public class HostClassAndPropertyDouble_getHostClass_1_SBTest {

    @Test
    public void testGetHostClass() {
        // Arrange: pick a concrete class to use as the host class
        Class<?> expectedHostClass = java.util.ArrayList.class;

        // Act: create the double and retrieve the host class
        HostClassAndPropertyDouble hostClassAndPropertyDouble =
                new HostClassAndPropertyDouble(expectedHostClass, "size");
        Class<?> actualHostClass = hostClassAndPropertyDouble.getHostClass();

        // Assert: the returned class must be exactly the one supplied to the constructor
        assertSame("getHostClass() should return the class supplied at construction",
                expectedHostClass, actualHostClass);
    }
}
