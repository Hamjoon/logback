package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

public class AppenderAttachableImpl_detachAppender_7_SDTest {

    @Test
    public void testDetachAppender() throws Exception {
        // Create the attachable implementation for a generic type (Object)
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Mock two appenders and add them
        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = (Appender<Object>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = (Appender<Object>) Mockito.mock(Appender.class);

        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Detach the first appender – should succeed and call stop()
        boolean removedFirst = attachable.detachAppender(appender1);
        assertTrue("Appender1 should be removed", removedFirst);
        Mockito.verify(appender1).stop();

        // Verify the internal state: appender1 is no longer attached, appender2 still is
        assertFalse("Appender1 should no longer be attached", attachable.isAttached(appender1));
        assertTrue("Appender2 should still be attached", attachable.isAttached(appender2));

        // Attempt to detach an appender that was never attached – should return false and not call stop()
        @SuppressWarnings("unchecked")
        Appender<Object> appender3 = (Appender<Object>) Mockito.mock(Appender.class);
        boolean removedThird = attachable.detachAppender(appender3);
        assertFalse("Non‑attached appender should not be removed", removedThird);
        Mockito.verify(appender3, Mockito.never()).stop();

        // Final sanity check: only one appender (appender2) remains attached
        // Use reflection to inspect the internal list size (since the class does not expose an iterator)
        Field listField = attachable.getClass().getDeclaredField("appenderList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Appender<Object>> internalList = (List<Appender<Object>>) listField.get(attachable);
        assertEquals("Exactly one appender should remain attached", 1, internalList.size());
        assertTrue("Appender2 should still be attached", internalList.contains(appender2));
    }
}
