package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ContextAwareBase_getDeclaredOrigin_4_SBDTest {

    @Test
    public void testGetDeclaredOrigin() {
        // 1. Default implementation – should return the instance itself ("this")
        ContextAwareBase defaultInstance = new ContextAwareBase() {};
        Object defaultOrigin = defaultInstance.getDeclaredOrigin();
        assertSame("Default getDeclaredOrigin() should return the instance itself", defaultInstance, defaultOrigin);

        // 2. Subclass overrides getDeclaredOrigin – should return the declared object
        class CustomContextAware extends ContextAwareBase {
            private final Object customOrigin = new Object();

            @Override
            protected Object getDeclaredOrigin() {
                return customOrigin;
            }

            // Helper to expose the custom origin for assertion
            Object getCustomOrigin() {
                return customOrigin;
            }
        }

        CustomContextAware customInstance = new CustomContextAware();
        Object overriddenOrigin = customInstance.getDeclaredOrigin();
        assertSame("Overridden getDeclaredOrigin() should return the custom origin object",
                customInstance.getCustomOrigin(), overriddenOrigin);
    }
}
