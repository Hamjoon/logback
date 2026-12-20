package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextAwareImpl_getOrigin_1_SBTest {

    @Test
    public void testGetOrigin() {
        // Arrange: create a distinct origin object
        String expectedOrigin = "testOrigin";

        // Act: instantiate ContextAwareImpl with the origin and retrieve it
        ContextAwareImpl contextAware = new ContextAwareImpl(expectedOrigin);
        Object actualOrigin = contextAware.getOrigin();

        // Assert: the returned origin should be the same instance that was supplied
        assertSame("The origin returned should be the same object passed to the constructor",
                expectedOrigin, actualOrigin);
    }
}
