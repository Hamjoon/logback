package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ContextAwareBase_getDeclaredOrigin_4_SDTest {

    // Subclass that simply exposes the protected getDeclaredOrigin() method
    private static class DefaultAware extends ContextAwareBase {
        Object publicGetDeclaredOrigin() {
            return getDeclaredOrigin();
        }
    }

    // Subclass that overrides getDeclaredOrigin() to return a custom object
    private static class CustomAware extends DefaultAware {
        @Override
        protected Object getDeclaredOrigin() {
            return "customOrigin";
        }
    }

    @Test
    public void testGetDeclaredOrigin() {
        // Default behavior: should return the instance itself ('this')
        DefaultAware defaultAware = new DefaultAware();
        Object defaultOrigin = defaultAware.publicGetDeclaredOrigin();
        assertSame("Default origin should be the instance itself", defaultAware, defaultOrigin);

        // Overridden behavior: should return the custom object
        CustomAware customAware = new CustomAware();
        Object customOrigin = customAware.publicGetDeclaredOrigin();
        assertEquals("Overridden origin should be the custom string", "customOrigin", customOrigin);
    }
}
