package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextAwareImpl_getOrigin_1_SBTest {

    @Test
    public void testGetOrigin() {
        // Arrange: create a distinct origin object and a minimal Context implementation
        String expectedOrigin = "testOrigin";
        Context context = new ContextBase();   // simple concrete Context implementation

        // Act: instantiate ContextAwareImpl with the context and origin, then retrieve it
        ContextAwareImpl contextAware = new ContextAwareImpl(context, expectedOrigin);
        Object actualOrigin = contextAware.getOrigin();

        // Assert: the returned origin should be the same instance that was supplied
        assertSame("The origin returned should be the same object passed to the constructor",
                expectedOrigin, actualOrigin);
    }
}
