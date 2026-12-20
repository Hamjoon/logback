package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ContextAwareBase#getDeclaredOrigin()}.
 */
public class ContextAwareBase_getDeclaredOrigin_4_STest {

    /**
     * Helper that uses reflection to set the private {@code declaredOrigin}
     * field of {@link ContextAwareBase}. This is required because the
     * {@code setDeclaredOrigin(Object)} method is not available in the
     * version of Logback used for the kata.
     */
    private static void setDeclaredOriginViaReflection(ContextAwareBase base, Object origin)
            throws Exception {
        Field f = ContextAwareBase.class.getDeclaredField("declaredOrigin");
        f.setAccessible(true);
        f.set(base, origin);
    }

    @Test
    public void testGetDeclaredOrigin() throws Exception {
        // Create a concrete instance of ContextAwareBase via an anonymous subclass
        ContextAwareBase base = new ContextAwareBase() {};

        // By default the declared origin should be the instance itself
        assertSame("Default declared origin should be the instance itself",
                base, base.getDeclaredOrigin());

        // Change the declared origin to a custom object using reflection
        Object customOrigin = new Object();
        setDeclaredOriginViaReflection(base, customOrigin);

        // Verify that getDeclaredOrigin now returns the custom object
        assertSame("Declared origin should be the custom object after setting it",
                customOrigin, base.getDeclaredOrigin());

        // Setting the declared origin back to null should be reflected as well
        setDeclaredOriginViaReflection(base, null);
        assertNull("Declared origin should be null after setting it to null",
                base.getDeclaredOrigin());
    }
}
