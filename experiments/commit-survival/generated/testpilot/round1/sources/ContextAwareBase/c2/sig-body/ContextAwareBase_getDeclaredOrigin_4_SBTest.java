package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextAwareBase_getDeclaredOrigin_4_SBTest {

    // Simple subclass to expose the protected setter for declaredOrigin
    private static class TestableContextAware extends ContextAwareBase {
        public void setDeclaredOrigin(Object origin) {
            // The protected field 'declaredOrigin' is accessible here
            super.declaredOrigin = origin;
        }

        // Expose the protected getDeclaredOrigin() as public for the test
        @Override
        public Object getDeclaredOrigin() {
            return super.getDeclaredOrigin();
        }

        // Minimal implementation of abstract methods (if any)
        @Override
        public void setContext(Context context) {
            // No-op for this test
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
        assertSame("Declared origin should return the object that was set", customOrigin, ca.getDeclaredOrigin());
    }
}
