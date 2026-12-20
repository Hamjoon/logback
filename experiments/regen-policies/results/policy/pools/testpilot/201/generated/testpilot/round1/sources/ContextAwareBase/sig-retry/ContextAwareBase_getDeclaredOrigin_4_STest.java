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
public class ContextAwareBase_getDeclaredOrigin_4_STest {

    /**
     * Simple subclass that exposes the protected {@code getDeclaredOrigin()}
     * and {@code setOrigin(Object)} methods for testing.
     */
    private static class TestableContextAware extends ContextAwareBase {
        /** Expose the protected getter for testing. */
        Object getDeclaredOriginPublic() {
            return super.getDeclaredOrigin();
        }

        /** Expose the protected setter for testing. */
        void setOriginPublic(Object origin) {
            super.setOrigin(origin);
        }
    }

    @Test
    public void testGetDeclaredOrigin() {
        // Create instance of the testable subclass.
        TestableContextAware ca = new TestableContextAware();

        // By default the origin should be null.
        assertNull("Origin should be null before it is set", ca.getDeclaredOriginPublic());

        // Set a non‑null origin and verify it is returned.
        Object origin1 = new Object();
        ca.setOriginPublic(origin1);
        assertSame("Origin should be the object that was set", origin1, ca.getDeclaredOriginPublic());

        // Change the origin to a different object (String) and verify.
        String origin2 = "myOrigin";
        ca.setOriginPublic(origin2);
        assertSame("Origin should be updated to the new value", origin2, ca.getDeclaredOriginPublic());

        // Reset the origin to null and verify.
        ca.setOriginPublic(null);
        assertNull("Origin should be null after being reset", ca.getDeclaredOriginPublic());
    }
}
