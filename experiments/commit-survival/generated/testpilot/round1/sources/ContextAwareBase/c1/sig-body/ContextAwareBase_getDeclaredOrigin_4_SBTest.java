package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextAwareBase_getDeclaredOrigin_4_SBTest {

    /**
     * Subclass that exposes the protected {@code getDeclaredOrigin()} method
     * and provides a helper to set the {@code declaredOrigin} field via reflection.
     */
    private static class TestableContextAware extends ContextAwareBase {
        Object getDeclaredOriginPublic() {
            return super.getDeclaredOrigin();
        }

        void setDeclaredOriginPublic(Object origin) {
            try {
                java.lang.reflect.Field f = ContextAwareBase.class.getDeclaredField("declaredOrigin");
                f.setAccessible(true);
                f.set(this, origin);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testGetDeclaredOrigin() {
        TestableContextAware ca = new TestableContextAware();

        // By default the declared origin should be null
        assertNull("Declared origin should be null before it is set", ca.getDeclaredOriginPublic());

        // Set a custom origin and verify that the getter returns the same instance
        String expectedOrigin = "myCustomOrigin";
        ca.setDeclaredOriginPublic(expectedOrigin);
        Object actualOrigin = ca.getDeclaredOriginPublic();

        assertEquals("Declared origin should return the value that was set", expectedOrigin, actualOrigin);
    }
}
