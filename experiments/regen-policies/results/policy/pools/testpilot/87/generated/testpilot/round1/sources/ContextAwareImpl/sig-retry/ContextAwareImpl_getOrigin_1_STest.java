package ch.qos.logback.core.spi;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextAwareImpl_getOrigin_1_STest {

    @Test
    public void testGetOrigin() {
        // Prepare a Context instance required by the constructor.
        ContextBase context = new ContextBase();

        // Test that the constructor which receives an explicit origin returns that same object.
        Object customOrigin = new Object();
        ContextAwareImpl implWithCustomOrigin = new ContextAwareImpl(context, customOrigin);
        assertSame(
                "getOrigin() should return the explicit origin passed to the constructor",
                customOrigin,
                implWithCustomOrigin.getOrigin()
        );

        // Test that passing a null origin makes the instance itself the origin.
        ContextAwareImpl implWithDefaultOrigin = new ContextAwareImpl(context, null);
        assertSame(
                "getOrigin() should return the instance itself when the origin argument is null",
                implWithDefaultOrigin,
                implWithDefaultOrigin.getOrigin()
        );
    }
}
