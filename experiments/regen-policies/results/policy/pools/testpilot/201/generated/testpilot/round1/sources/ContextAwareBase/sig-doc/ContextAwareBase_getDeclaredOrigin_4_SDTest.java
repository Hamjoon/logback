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
 * Tests for {@link ContextAwareBase#getDeclaredOrigin()}.
 */
public class ContextAwareBase_getDeclaredOrigin_4_SDTest {

    /**
     * Verifies that the default implementation returns the instance itself
     * (i.e. “this”) and that a subclass overriding the method can provide a
     * custom origin.
     */
    @Test
    public void testGetDeclaredOrigin() {
        // Default behaviour – should return the same instance.
        DefaultAware defaultAware = new DefaultAware();
        Object defaultOrigin = defaultAware.getOrigin();
        assertSame("Default origin should be the instance itself", defaultAware, defaultOrigin);

        // Overridden behaviour – should return the custom object.
        OverriddenAware overriddenAware = new OverriddenAware();
        Object overriddenOrigin = overriddenAware.getOrigin();
        assertEquals("Overridden origin should be the custom string", "customOrigin", overriddenOrigin);
        assertNotSame("Overridden origin must not be the instance itself", overriddenAware, overriddenOrigin);
    }

    /**
     * Simple subclass that does not override {@code getDeclaredOrigin()}.
     * Provides a public accessor to the protected method for testing.
     */
    private static class DefaultAware extends ContextAwareBase {
        public Object getOrigin() {
            return getDeclaredOrigin(); // calls ContextAwareBase implementation
        }
    }

    /**
     * Subclass that overrides {@code getDeclaredOrigin()} to return a custom
     * origin object.
     */
    private static class OverriddenAware extends ContextAwareBase {
        @Override
        protected Object getDeclaredOrigin() {
            return "customOrigin";
        }

        public Object getOrigin() {
            // Calls the overridden method (dynamic dispatch)
            return getDeclaredOrigin();
        }
    }
}
