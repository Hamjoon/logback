package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextAwareImpl_getOrigin_1_STest {

    @Test
    public void testGetOrigin() {
        // Test that the constructor which receives an explicit origin returns that same object.
        Object customOrigin = new Object();
        ContextAwareImpl implWithCustomOrigin = new ContextAwareImpl(customOrigin);
        assertSame("getOrigin() should return the explicit origin passed to the constructor",
                customOrigin, implWithCustomOrigin.getOrigin());

        // Test that the no‑arg constructor uses the instance itself as the origin.
        ContextAwareImpl implWithDefaultOrigin = new ContextAwareImpl();
        assertSame("getOrigin() should return the instance itself when no origin is supplied",
                implWithDefaultOrigin, implWithDefaultOrigin.getOrigin());
    }
}
