package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextAwareImpl#getOrigin()}.
 */
public class ContextAwareImpl_getOrigin_1_STest {

    /**
     * Verifies that {@code getOrigin()} returns the object supplied to the constructor,
     * and that the no‑arg constructor uses the instance itself as the origin.
     */
    @Test
    public void testGetOrigin() {
        // ---- explicit origin supplied via constructor ----
        String explicitOrigin = "explicitOrigin";
        TestAware explicitAware = new TestAware(explicitOrigin);
        assertSame("getOrigin() should return the explicit origin supplied to the constructor",
                explicitOrigin, explicitAware.exposeOrigin());

        // ---- default constructor (no explicit origin) ----
        TestAware defaultAware = new TestAware(); // uses ContextAwareImpl() which sets origin = this
        assertSame("getOrigin() should return the instance itself when the no‑arg constructor is used",
                defaultAware, defaultAware.exposeOrigin());
    }

    /**
     * Simple concrete subclass that makes the protected {@code getOrigin()} method visible for testing.
     */
    private static class TestAware extends ContextAwareImpl {
        TestAware() {
            super(); // calls ContextAwareImpl() – origin should be this
        }

        TestAware(Object origin) {
            super(origin);
        }

        /** Exposes the protected {@code getOrigin()} method. */
        Object exposeOrigin() {
            return super.getOrigin();
        }

        // The following overrides are not required for this test but satisfy the abstract contract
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
}
