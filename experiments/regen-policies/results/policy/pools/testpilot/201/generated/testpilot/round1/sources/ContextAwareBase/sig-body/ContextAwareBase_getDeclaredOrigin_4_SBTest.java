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
 * Tests for the protected {@code getDeclaredOrigin()} method of {@link ContextAwareBase}.
 */
public class ContextAwareBase_getDeclaredOrigin_4_SBTest {

    /**
     * Simple concrete subclass that exposes the protected members of {@link ContextAwareBase}
     * for testing purposes.
     */
    private static class TestableContextAware extends ContextAwareBase {
        // expose the protected getter
        public Object exposeGetDeclaredOrigin() {
            return super.getDeclaredOrigin();
        }

        // allow setting the protected field directly
        public void setDeclaredOrigin(Object origin) {
            this.declaredOrigin = origin;
        }
    }

    @Test
    public void testGetDeclaredOrigin() {
        TestableContextAware ca = new TestableContextAware();

        // By default the declared origin should be null
        assertNull("Declared origin should be null before any assignment", ca.exposeGetDeclaredOrigin());

        // Assign a custom origin and verify the getter returns it
        String customOrigin = "myCustomOrigin";
        ca.setDeclaredOrigin(customOrigin);
        assertEquals("Declared origin should return the value that was set",
                customOrigin, ca.exposeGetDeclaredOrigin());

        // Change the origin to a different object (e.g., another ContextAwareBase instance)
        TestableContextAware another = new TestableContextAware();
        ca.setDeclaredOrigin(another);
        assertSame("Declared origin should return the exact object that was set",
                another, ca.exposeGetDeclaredOrigin());
    }
}
