package ch.qos.logback.core.spi;

import ch.qos.logback.core.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for the protected {@code getDeclaredOrigin()} method of {@link ContextAwareBase}.
 */
public class ContextAwareBase_getDeclaredOrigin_4_SBTest {

    /**
     * Simple concrete subclass that exposes the protected {@code getDeclaredOrigin()}
     * method of {@link ContextAwareBase} for testing purposes.
     */
    private static class TestableContextAware extends ContextAwareBase {
        // expose the protected getter
        public Object exposeGetDeclaredOrigin() {
            return super.getDeclaredOrigin();
        }
    }

    /**
     * Helper that uses reflection to set the {@code declaredOrigin} field, which is
     * {@code final} in {@link ContextAwareBase}. This is only for test purposes.
     */
    private static void setDeclaredOrigin(ContextAwareBase instance, Object origin) throws Exception {
        Field field = ContextAwareBase.class.getDeclaredField("declaredOrigin");
        field.setAccessible(true);

        // remove the final modifier so we can assign a new value
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);

        field.set(instance, origin);
    }

    @Test
    public void testGetDeclaredOrigin() throws Exception {
        TestableContextAware ca = new TestableContextAware();

        // By default the declared origin should be null
        assertNull("Declared origin should be null before any assignment", ca.exposeGetDeclaredOrigin());

        // Assign a custom origin and verify the getter returns it
        String customOrigin = "myCustomOrigin";
        setDeclaredOrigin(ca, customOrigin);
        assertEquals("Declared origin should return the value that was set",
                customOrigin, ca.exposeGetDeclaredOrigin());

        // Change the origin to a different object (e.g., another ContextAwareBase instance)
        TestableContextAware another = new TestableContextAware();
        setDeclaredOrigin(ca, another);
        assertSame("Declared origin should return the exact object that was set",
                another, ca.exposeGetDeclaredOrigin());
    }
}
