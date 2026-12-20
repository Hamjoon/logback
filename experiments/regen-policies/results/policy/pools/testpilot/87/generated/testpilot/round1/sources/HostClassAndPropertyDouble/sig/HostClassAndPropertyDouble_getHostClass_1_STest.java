package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble;
import org.junit.Test;
import static org.junit.Assert.*;

public class HostClassAndPropertyDouble_getHostClass_1_STest {

    @Test
    public void testGetHostClass() {
        // Arrange: create a HostClassAndPropertyDouble with a known host class
        HostClassAndPropertyDouble hostClassAndProperty = new HostClassAndPropertyDouble(String.class, "dummyProperty");

        // Act: retrieve the host class via the method under test
        Class<?> hostClass = hostClassAndProperty.getHostClass();

        // Assert: the returned class should be exactly the one supplied at construction
        assertSame("The host class returned by getHostClass() should be the same as the one provided in the constructor.",
                String.class, hostClass);
    }
}
