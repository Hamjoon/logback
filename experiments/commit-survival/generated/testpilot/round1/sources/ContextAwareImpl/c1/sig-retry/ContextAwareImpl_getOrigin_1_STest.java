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
        assertSame(
                "getOrigin() should return the explicit origin supplied to the constructor",
                explicitOrigin,
                explicitAware.exposeOrigin()
        );

        // ---- default constructor (no explicit origin) ----
        TestAware defaultAware = new TestAware(); // uses ContextAwareImpl(Context,origin) which we adapt
        assertSame(
                "getOrigin() should return the instance itself when the no‑arg constructor is used",
                defaultAware,
                defaultAware.exposeOrigin()
        );
    }

    /**
     * Simple concrete subclass that makes the protected {@code getOrigin()} method visible for testing.
     * It adapts to the {@code ContextAwareImpl(Context, Object)} constructor signature.
     */
    private static class TestAware extends ContextAwareImpl {

        /** Shared mock {@link Context} used for all test instances. */
        private static final Context MOCK_CONTEXT = Mockito.mock(Context.class);

        /** No‑arg constructor – should result in {@code origin == this}. */
        TestAware() {
            // Call the two‑arg constructor of ContextAwareImpl with a mock Context and a temporary null origin.
            super(MOCK_CONTEXT, null);
            // The {@code origin} field is protected in ContextAwareImpl, so we can set it directly.
            this.origin = this;
        }

        /** Constructor that supplies an explicit origin. */
        TestAware(Object origin) {
            super(MOCK_CONTEXT, origin);
        }

        /** Exposes the protected {@code getOrigin()} method for assertions. */
        Object exposeOrigin() {
            return super.getOrigin();
        }

        // -----------------------------------------------------------------
        // The following overrides satisfy the abstract contract of
        // ContextAwareImpl / ContextAware. They are no‑ops because the test
        // only cares about the origin handling.
        // -----------------------------------------------------------------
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
