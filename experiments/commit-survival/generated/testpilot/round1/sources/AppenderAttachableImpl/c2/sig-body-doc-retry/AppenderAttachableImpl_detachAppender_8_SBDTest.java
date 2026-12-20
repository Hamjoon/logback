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
    public void testDetachAppender() {
        // Create the object under test
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Mock two appenders with distinct names
        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(appender1.getName()).thenReturn("app1");

        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(appender2.getName()).thenReturn("app2");

        // Attach both appenders
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // 1. Detach an existing appender by name – should return true and remove it
        boolean removed = attachable.detachAppender("app1");
        assertTrue("Existing appender should be removed", removed);
        assertNull("Appender 'app1' should no longer be reachable", attachable.getAppender("app1"));

        // 2. Attempt to detach a non‑existent appender – should return false
        boolean notRemoved = attachable.detachAppender("nonexistent");
        assertFalse("Non‑existent appender should not be removed", notRemoved);

        // 3. Attempt to detach with a null name – should return false
        // Cast null to String to disambiguate the overloaded method call
        boolean nullRemoved = attachable.detachAppender((String) null);
        assertFalse("Null name should not remove any appender", nullRemoved);

        // Verify that the other appender is still attached
        assertNotNull("Appender 'app2' should still be present", attachable.getAppender("app2"));
    }
}
