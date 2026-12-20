package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ContextAwareBase_getDeclaredOrigin_4_SDTest {

    /**
     * Helper subclass that exposes the protected {@code getDeclaredOrigin()} method.
     */
    private static class ExposedContextAwareBase extends ContextAwareBase {
        Object getOrigin() {
            return super.getDeclaredOrigin();
        }
    }

    /**
     * Subclass that overrides {@code getDeclaredOrigin()} to return a custom value.
     */
    private static class OverriddenContextAwareBase extends ContextAwareBase {
        @Override
        protected Object getDeclaredOrigin() {
            return "customOrigin";
        }

        /**
         * Calls the (potentially overridden) {@code getDeclaredOrigin()} method.
         * Using {@code super.getDeclaredOrigin()} would bypass the override,
         * so we invoke the method directly.
         */
        Object getOrigin() {
            return getDeclaredOrigin(); // invokes the overridden method
        }
    }

    @Test
    public void testGetDeclaredOrigin() {
        // Default behavior: should return the instance itself ('this')
        ExposedContextAwareBase defaultInstance = new ExposedContextAwareBase();
        Object defaultOrigin = defaultInstance.getOrigin();
        assertSame("Default getDeclaredOrigin() should return the instance itself",
                defaultInstance, defaultOrigin);

        // Overridden behavior: should return the custom value
        OverriddenContextAwareBase overriddenInstance = new OverriddenContextAwareBase();
        Object overriddenOrigin = overriddenInstance.getOrigin();
        assertEquals("Overridden getDeclaredOrigin() should return the custom value",
                "customOrigin", overriddenOrigin);
    }
}
