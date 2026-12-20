package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#detachAppender(Appender)}.
 */
public class AppenderAttachableImpl_detachAppender_7_STest {

    @Test
    public void testDetachAppender() {
        // Create the attachable object that will hold appenders
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Mock two distinct appenders
        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = (Appender<Object>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = (Appender<Object>) Mockito.mock(Appender.class);

        // Attach the first appender and verify it is attached
        attachable.addAppender(appender1);
        assertTrue("Appender1 should be attached after addAppender()", attachable.isAttached(appender1));

        // Detach the attached appender – should return true and actually remove it
        assertTrue("detachAppender should return true for an attached appender", attachable.detachAppender(appender1));
        assertFalse("Appender1 should no longer be attached after detach", attachable.isAttached(appender1));

        // Trying to detach the same appender again – should return false
        assertFalse("detachAppender should return false when the appender is not attached", attachable.detachAppender(appender1));

        // Detach an appender that was never attached – should also return false
        assertFalse("detachAppender should return false for a never‑attached appender", attachable.detachAppender(appender2));
    }
}
