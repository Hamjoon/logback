package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#isAttached(Appender)}.
 */
public class AppenderAttachableImpl_isAttached_5_SDTest {

    @Test
    public void testIsAttached() {
        // Create the attachable implementation for a concrete event type (String)
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // Mock two distinct appenders
        @SuppressWarnings("unchecked")
        Appender<String> appenderA = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appenderB = (Appender<String>) Mockito.mock(Appender.class);

        // Initially, neither appender is attached
        assertFalse("Appender A should not be attached before adding", attachable.isAttached(appenderA));
        assertFalse("Appender B should not be attached before adding", attachable.isAttached(appenderB));

        // Attach appenderA
        attachable.addAppender(appenderA);

        // Verify that appenderA is now reported as attached, while appenderB is still not
        assertTrue("Appender A should be reported as attached after adding", attachable.isAttached(appenderA));
        assertFalse("Appender B should still not be attached", attachable.isAttached(appenderB));

        // Remove appenderA and verify the state changes accordingly
        attachable.detachAppender(appenderA);
        assertFalse("Appender A should no longer be attached after removal", attachable.isAttached(appenderA));
    }
}
