package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ContextAwareBase_getDeclaredOrigin_4_SDTest {

    // Subclass that does not override getDeclaredOrigin – should return 'this'
    static class DefaultAware extends ContextAwareBase {
        // expose the protected method for testing
        public Object declaredOrigin() {
            return getDeclaredOrigin();
        }
    }

    // Subclass that overrides getDeclaredOrigin – should return the overridden value
    static class OverriddenAware extends ContextAwareBase {
        @Override
        protected Object getDeclaredOrigin() {
            return "customOrigin";
        }

        public Object declaredOrigin() {
            return getDeclaredOrigin();
        }
    }

    @Test
    public void testGetDeclaredOrigin() {
        // Test default behavior
        DefaultAware defaultAware = new DefaultAware();
        assertSame("Default declared origin should be the instance itself",
                defaultAware, defaultAware.declaredOrigin());

        // Test overridden behavior
        OverriddenAware overriddenAware = new OverriddenAware();
        assertEquals("Overridden declared origin should return the custom value",
                "customOrigin", overriddenAware.declaredOrigin());
    }
}
