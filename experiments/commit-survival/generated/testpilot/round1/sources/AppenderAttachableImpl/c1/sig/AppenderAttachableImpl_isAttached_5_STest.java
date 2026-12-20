package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#isAttached(Appender)}.
 */
public class AppenderAttachableImpl_isAttached_5_STest {

    @Test
    public void testIsAttached() {
        // Create an attachable that works with String events
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // Mock two distinct appenders
        @SuppressWarnings("unchecked")
        Appender<String> appender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = (Appender<String>) Mockito.mock(Appender.class);

        // Initially, no appender is attached
        assertFalse("Appender1 should not be attached initially", attachable.isAttached(appender1));
        assertFalse("Appender2 should not be attached initially", attachable.isAttached(appender2));

        // Attach the first appender and verify
        attachable.addAppender(appender1);
        assertTrue("Appender1 should be attached after addAppender", attachable.isAttached(appender1));
        assertFalse("Appender2 should still be unattached", attachable.isAttached(appender2));

        // Detach the first appender and verify it is no longer attached
        attachable.detachAppender(appender1);
        assertFalse("Appender1 should not be attached after detachAppender", attachable.isAttached(appender1));
    }
}
