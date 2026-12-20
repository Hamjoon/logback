package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class AppenderAttachableImpl_detachAppender_8_SDTest {

    @Test
    public void testDetachAppender() {
        // Create the attachable implementation (raw type works, but we use Object as the event type)
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Mock two distinct appenders with different names
        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(appender1.getName()).thenReturn("app1");

        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(appender2.getName()).thenReturn("app2");

        // Add both appenders to the attachable
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // 1. Detach an existing appender – should return true and actually remove it
        assertTrue("Existing appender should be detached", attachable.detachAppender("app1"));
        assertNull("Detached appender must no longer be reachable", attachable.getAppender("app1"));
        assertNotNull("Other appender must still be present", attachable.getAppender("app2"));

        // 2. Attempt to detach a name that is not present – should return false
        assertFalse("Non‑existent appender cannot be detached", attachable.detachAppender("doesNotExist"));

        // 3. Attempt to detach with a null name – should return false and leave state unchanged
        assertFalse("Null name must not detach anything", attachable.detachAppender(null));
        assertNotNull("Existing appender must still be present after null detach", attachable.getAppender("app2"));

        // 4. Attempt to detach the same appender again – should return false
        assertFalse("Already detached appender cannot be detached again", attachable.detachAppender("app1"));

        // 5. Verify that only one appender remains in the internal collection
        int remaining = 0;
        for (Appender<Object> a : attachable.iteratorForAppenders()) {
            remaining++;
        }
        assertEquals("Exactly one appender should remain after detach operations", 1, remaining);
    }
}
