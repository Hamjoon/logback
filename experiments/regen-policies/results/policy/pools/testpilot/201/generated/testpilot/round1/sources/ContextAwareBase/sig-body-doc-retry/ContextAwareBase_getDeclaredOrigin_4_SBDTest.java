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

public class ContextAwareBase_getDeclaredOrigin_4_SBDTest {

    /**
     * Subclass of {@link ContextAwareBase} that exposes the protected
     * {@code setDeclaredOrigin(Object)} method as a public one for testing
     * purposes.
     */
    private static class TestableContextAwareBase extends ContextAwareBase {
        public void setDeclaredOriginPublic(Object origin) {
            super.setDeclaredOrigin(origin);
        }
    }

    @Test
    public void testGetDeclaredOrigin() {
        // Create a ContextAwareBase instance (via the testable subclass)
        TestableContextAwareBase base = new TestableContextAwareBase();

        // By default the declared origin should be the instance itself
        Object defaultOrigin = base.getDeclaredOrigin();
        assertSame("Default declared origin should be the instance itself", base, defaultOrigin);

        // Change the declared origin to a custom object
        String customOrigin = "customOrigin";
        base.setDeclaredOriginPublic(customOrigin);

        // Verify that getDeclaredOrigin now returns the custom object
        Object afterSetOrigin = base.getDeclaredOrigin();
        assertEquals("Declared origin should reflect the custom object after setDeclaredOrigin",
                customOrigin, afterSetOrigin);
    }
}
