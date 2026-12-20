package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;

/**
 * Tests for {@link HostClassAndPropertyDouble#getHostClass()}.
 */
public class HostClassAndPropertyDouble_getHostClass_1_STest {

    @Test
    public void testGetHostClass() {
        // Arrange: create a HostClassAndPropertyDouble with a known host class
        Class<?> expectedHostClass = ArrayList.class;
        String propertyName = "size"; // the property name is irrelevant for this test
        HostClassAndPropertyDouble hostClassAndProperty = new HostClassAndPropertyDouble(expectedHostClass, propertyName);

        // Act: retrieve the host class via the method under test
        Class<?> actualHostClass = hostClassAndProperty.getHostClass();

        // Assert: the returned class must be the same instance that was supplied to the constructor
        assertSame("The host class returned by getHostClass() should be the same as the one supplied to the constructor",
                expectedHostClass, actualHostClass);
    }
}
