package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import org.mockito.Mockito;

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
        Context mockContext = Mockito.mock(Context.class);
        Object explicitOrigin = new Object();
        ContextAwareImpl explicitInstance = new ContextAwareImpl(mockContext, explicitOrigin);

        Object returnedExplicit = getOriginMethod.invoke(explicitInstance);
        assertSame(
                "The origin returned should be the explicit object passed to the constructor",
                explicitOrigin,
                returnedExplicit
        );

        // -----------------------------------------------------------------
        // 2. No‑arg style constructor – origin should default to the instance itself.
        //    In this version of ContextAwareImpl the constructor requires a Context,
        //    so we pass a mock Context and a null origin to trigger the default behaviour.
        // -----------------------------------------------------------------
        ContextAwareImpl defaultInstance = new ContextAwareImpl(mockContext, null);

        Object returnedDefault = getOriginMethod.invoke(defaultInstance);
        assertSame(
                "When the origin is null, getOrigin() should return the instance itself",
                defaultInstance,
                returnedDefault
        );
    }
}
