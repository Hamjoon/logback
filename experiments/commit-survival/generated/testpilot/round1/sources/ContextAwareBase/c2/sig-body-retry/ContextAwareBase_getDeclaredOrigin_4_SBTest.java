package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ContextAwareBase_getDeclaredOrigin_4_SBTest {

    // Simple subclass to expose the protected getter for declaredOrigin
    private static class TestableContextAware extends ContextAwareBase {

        /**
         * Sets the {@code declaredOrigin} field via reflection because the field is
         * declared {@code final} in {@link ContextAwareBase}.
         *
         * @param origin the origin object to set
         */
        public void setDeclaredOrigin(Object origin) {
            try {
                Field f = ContextAwareBase.class.getDeclaredField("declaredOrigin");
                f.setAccessible(true);
                f.set(this, origin);
            } catch (Exception e) {
                throw new RuntimeException("Unable to set declaredOrigin via reflection", e);
            }
        }

        // Expose the protected getDeclaredOrigin() as public for the test
        @Override
        public Object getDeclaredOrigin() {
            return super.getDeclaredOrigin();
        }

        // Minimal implementation of abstract methods (if any)
        @Override
        public void setContext(Context context) {
            // No‑op for this test
        }

        @Override
        public Context getContext() {
            return null;
        }
    }

    @Test
    public void testGetDeclaredOrigin() {
        TestableContextAware ca = new TestableContextAware();

        // Initially, declaredOrigin should be null
        assertNull("Declared origin should be null before being set", ca.getDeclaredOrigin());

        // Set a custom origin object
        Object customOrigin = new Object();
        ca.setDeclaredOrigin(customOrigin);

        // Verify that getDeclaredOrigin returns the same object that was set
        assertSame("Declared origin should return the object that was set",
                customOrigin, ca.getDeclaredOrigin());
    }
}
