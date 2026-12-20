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
public class ContextAwareImpl_getOrigin_1_SBTest {

    /**
     * Simple subclass that exposes the protected {@code getOrigin()} method.
     */
    private static class ExposedContextAware extends ContextAwareImpl {
        // Constructor that forwards the custom origin to the protected super‑constructor.
        ExposedContextAware(Object origin) {
            super(Mockito.mock(Context.class), origin);
        }

        // Default constructor – uses the no‑arg super constructor (origin = this).
        ExposedContextAware() {
            super(Mockito.mock(Context.class), null);
        }

        // Public wrapper to call the protected method.
        Object exposeGetOrigin() {
            return getOrigin();
        }
    }

    @Test
    public void testGetOrigin() {
        // ---- Custom origin case -------------------------------------------------
        Object customOrigin = new Object();
        ExposedContextAware withCustomOrigin = new ExposedContextAware(customOrigin);
        assertSame("When a custom origin is supplied, getOrigin() must return it",
                customOrigin, withCustomOrigin.exposeGetOrigin());

        // ---- Default constructor case -------------------------------------------
        ExposedContextAware withDefaultOrigin = new ExposedContextAware();
        assertSame("When the default constructor is used, getOrigin() must return the instance itself",
                withDefaultOrigin, withDefaultOrigin.exposeGetOrigin());
    }
}
