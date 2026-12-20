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

import java.lang.reflect.Field;

/**
 * Tests for the protected {@code getDeclaredOrigin()} method of {@link ContextAwareBase}.
 */
public class ContextAwareBase_getDeclaredOrigin_4_SBTest {

    /**
     * Simple concrete subclass that exposes the protected {@code getDeclaredOrigin()} method.
     */
    private static class TestAware extends ContextAwareBase {
        Object getDeclaredOriginPublic() {
            return super.getDeclaredOrigin();
        }
    }

    @Test
    public void testGetDeclaredOrigin() throws Exception {
        // Arrange: create the test instance
        TestAware aware = new TestAware();

        // By default the declared origin should be the instance itself (fallback behavior)
        assertSame("Declared origin should default to the instance itself before any assignment",
                aware, aware.getDeclaredOriginPublic());

        // Use reflection to set the private/protected field 'declaredOrigin' to a known value
        Field declaredOriginField = ContextAwareBase.class.getDeclaredField("declaredOrigin");
        declaredOriginField.setAccessible(true);
        Object expectedOrigin = new Object();
        declaredOriginField.set(aware, expectedOrigin);

        // Act: retrieve the origin via the public wrapper
        Object actualOrigin = aware.getDeclaredOriginPublic();

        // Assert: the retrieved value matches the one we set
        assertSame("getDeclaredOrigin() should return the value assigned to declaredOrigin",
                expectedOrigin, actualOrigin);
    }
}
