package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#detachAppender(String)}.
 */
public class AppenderAttachableImpl_detachAppender_8_SBDTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testDetachAppender() {
        // Create the attachable implementation for a generic Object payload
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Mock two appenders with distinct names
        Appender<Object> appenderA = Mockito.mock(Appender.class);
        Mockito.when(appenderA.getName()).thenReturn("appenderA");

        Appender<Object> appenderB = Mockito.mock(Appender.class);
        Mockito.when(appenderB.getName()).thenReturn("appenderB");

        // Attach both appenders
        attachable.addAppender(appenderA);
        attachable.addAppender(appenderB);

        // -----------------------------------------------------------------
        // 1. Detach an existing appender by name – should succeed and remove it
        // -----------------------------------------------------------------
        boolean removedA = attachable.detachAppender("appenderA");
        assertTrue("Existing appender should be detached", removedA);
        assertFalse("Appender A should no longer be attached", attachable.isAttached(appenderA));
        assertTrue("Appender B should still be attached", attachable.isAttached(appenderB));

        // -----------------------------------------------------------------
        // 2. Attempt to detach a non‑existent appender – should return false
        // -----------------------------------------------------------------
        boolean removedNonExisting = attachable.detachAppender("nonExisting");
        assertFalse("Detaching a non‑existent appender must return false", removedNonExisting);
        // State must be unchanged
        assertTrue("Appender B must still be attached", attachable.isAttached(appenderB));

        // -----------------------------------------------------------------
        // 3. Pass a null name – should return false and not affect the list
        // -----------------------------------------------------------------
        // Cast null to String to disambiguate the overloaded method call
        boolean removedNull = attachable.detachAppender((String) null);
        assertFalse("Detaching with null name must return false", removedNull);
        assertTrue("Appender B must still be attached after null request", attachable.isAttached(appenderB));
    }
}
