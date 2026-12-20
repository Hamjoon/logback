package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;

/**
 * Test for {@link HostClassAndPropertyDouble#getHostClass()}.
 */
public class HostClassAndPropertyDouble_getHostClass_1_SBTest {

    @Test
    public void testGetHostClass() {
        // Arrange: create a double with a known host class
        Class<?> expectedHostClass = ArrayList.class;
        HostClassAndPropertyDouble hostClassAndPropertyDouble =
                new HostClassAndPropertyDouble(expectedHostClass, "dummyProperty");

        // Act: retrieve the host class via the method under test
        Class<?> actualHostClass = hostClassAndPropertyDouble.getHostClass();

        // Assert: the returned class must be the same instance we supplied
        assertSame("The host class returned by getHostClass() should be the one supplied to the constructor",
                expectedHostClass, actualHostClass);
    }
}
