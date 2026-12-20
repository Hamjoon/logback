package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextAwareBase#getDeclaredOrigin()}.
 */
public class ContextAwareBase_getDeclaredOrigin_4_STest {

    /**
     * Verifies that {@code getDeclaredOrigin()} returns the object supplied via
     * a custom {@code setContextAndOrigin} method and, when that overload is not used,
     * defaults to the {@code ContextAwareBase} instance itself.
     */
    @Test
    public void testGetDeclaredOrigin() {
        // Mock a Context – its behaviour is irrelevant for this test.
        Context mockContext = Mockito.mock(Context.class);

        // --------------------------------------------------------------------
        // 1. Explicit origin supplied via the custom setContextAndOrigin method.
        // --------------------------------------------------------------------
        Object explicitOrigin = new String("explicit-origin");
        TestAware awareWithExplicitOrigin = new TestAware();
        awareWithExplicitOrigin.setContextAndOrigin(mockContext, explicitOrigin);

        // The declared origin must be exactly the object we passed.
        assertSame(
                "Declared origin should be the explicit object set via setContextAndOrigin",
                explicitOrigin,
                awareWithExplicitOrigin.getDeclaredOrigin()
        );

        // --------------------------------------------------------------------
        // 2. No explicit origin – the default should be the ContextAwareBase instance.
        // --------------------------------------------------------------------
        TestAware awareWithDefaultOrigin = new TestAware();
        awareWithDefaultOrigin.setContextPublic(mockContext); // uses the one‑arg overload

        // The declared origin must be the instance itself.
        assertSame(
                "Declared origin should default to the ContextAwareBase instance when no explicit origin is supplied",
                awareWithDefaultOrigin,
                awareWithDefaultOrigin.getDeclaredOrigin()
        );
    }

    /**
     * Simple concrete subclass exposing the protected {@code setContext} methods
     * of {@link ContextAwareBase} and providing a way to set the {@code origin}
     * field for testing.
     */
    private static class TestAware extends ContextAwareBase {
        /** Expose the one‑argument protected method. */
        public void setContextPublic(Context ctx) {
            super.setContext(ctx);
        }

        /**
         * Set both the context and an explicit origin.
         * <p>
         * The {@code origin} field in {@link ContextAwareBase} is {@code protected},
         * so we can assign it directly.
         */
        public void setContextAndOrigin(Context ctx, Object origin) {
            super.setContext(ctx);
            this.origin = origin;   // direct access to the protected field
        }
    }
}
