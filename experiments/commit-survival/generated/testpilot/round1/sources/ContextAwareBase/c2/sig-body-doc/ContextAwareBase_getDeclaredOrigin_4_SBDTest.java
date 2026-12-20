package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextAwareBase_getDeclaredOrigin_4_SBDTest {

    /**
     * A concrete subclass that exposes the protected {@code getDeclaredOrigin}
     * and {@code setDeclaredOrigin} methods for testing purposes.
     */
    private static class TestableContextAware extends ContextAwareBase {
        TestableContextAware() {
            super();
        }

        // expose the protected getter
        Object getDeclaredOriginPublic() {
            return super.getDeclaredOrigin();
        }

        // expose the protected setter
        void setDeclaredOriginPublic(Object origin) {
            super.setDeclaredOrigin(origin);
        }

        // The abstract methods from ContextAwareBase that are not needed for this test
        @Override
        public void addStatus(Status status) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addError(String msg) {
            // no‑op for test
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void setContext(Context context) {
            // no‑op for test
        }

        @Override
        public Context getContext() {
            return null;
        }

        @Override
        public void setStatusManager(StatusManager statusManager) {
            // no‑op for test
        }

        @Override
        public StatusManager getStatusManager() {
            return null;
        }
    }

    @Test
    public void testGetDeclaredOrigin() {
        // Create the testable instance
        TestableContextAware ca = new TestableContextAware();

        // By default the declared origin should be the instance itself
        assertSame("Default declared origin should be the instance itself",
                ca, ca.getDeclaredOriginPublic());

        // Change the declared origin to a different object
        Object customOrigin = new Object();
        ca.setDeclaredOriginPublic(customOrigin);

        // Now the getter should return the custom object
        assertSame("Declared origin should reflect the value set via setDeclaredOrigin",
                customOrigin, ca.getDeclaredOriginPublic());
    }
}
