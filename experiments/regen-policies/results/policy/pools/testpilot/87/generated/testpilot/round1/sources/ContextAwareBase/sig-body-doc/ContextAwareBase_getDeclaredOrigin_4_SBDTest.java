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
public class ContextAwareBase_getDeclaredOrigin_4_SBDTest {

    /** Simple subclass that exposes the protected {@code getDeclaredOrigin()} method. */
    private static class ExposedContextAware extends ContextAwareBase {
        Object exposeDeclaredOrigin() {
            return getDeclaredOrigin();
        }
    }

    /** Subclass that overrides {@code getDeclaredOrigin()} to return a custom origin. */
    private static class OverriddenContextAware extends ContextAwareBase {
        private final Object customOrigin;

        OverriddenContextAware(Object customOrigin) {
            this.customOrigin = customOrigin;
        }

        @Override
        protected Object getDeclaredOrigin() {
            return customOrigin;
        }

        Object exposeDeclaredOrigin() {
            return getDeclaredOrigin();
        }
    }

    @Test
    public void testGetDeclaredOrigin() {
        // Default behavior: declared origin should be the instance itself.
        ExposedContextAware defaultInstance = new ExposedContextAware();
        assertSame("Default declared origin should be the instance itself",
                defaultInstance, defaultInstance.exposeDeclaredOrigin());

        // Overridden behavior: declared origin should be the custom object supplied.
        String custom = "myCustomOrigin";
        OverriddenContextAware overriddenInstance = new OverriddenContextAware(custom);
        assertEquals("Overridden declared origin should return the custom object",
                custom, overriddenInstance.exposeDeclaredOrigin());
    }
}
