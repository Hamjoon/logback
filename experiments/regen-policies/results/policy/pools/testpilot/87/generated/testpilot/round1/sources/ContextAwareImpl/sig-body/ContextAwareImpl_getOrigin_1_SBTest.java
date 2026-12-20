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
import java.lang.reflect.Method;

/**
 * Tests for the protected {@code getOrigin()} method of {@link ContextAwareImpl}.
 */
public class ContextAwareImpl_getOrigin_1_SBTest {

    @Test
    public void testGetOrigin() throws Exception {
        // Obtain the protected method via reflection and make it accessible.
        Method getOriginMethod = ContextAwareImpl.class.getDeclaredMethod("getOrigin");
        getOriginMethod.setAccessible(true);

        // -----------------------------------------------------------------
        // 1. Explicit origin supplied via the constructor.
        // -----------------------------------------------------------------
        Object explicitOrigin = new Object();
        ContextAwareImpl explicitInstance = new ContextAwareImpl(explicitOrigin);

        Object returnedExplicit = getOriginMethod.invoke(explicitInstance);
        assertSame("The origin returned should be the explicit object passed to the constructor",
                explicitOrigin, returnedExplicit);

        // -----------------------------------------------------------------
        // 2. No‑arg constructor – origin should default to the instance itself.
        // -----------------------------------------------------------------
        ContextAwareImpl defaultInstance = new ContextAwareImpl();

        Object returnedDefault = getOriginMethod.invoke(defaultInstance);
        assertSame("When using the no‑arg constructor, origin should be the instance itself",
                defaultInstance, returnedDefault);
    }
}
