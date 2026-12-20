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
        // Create an attachable instance for String events
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // Mock two distinct appenders
        Appender<String> appenderA = Mockito.mock(Appender.class);
        Appender<String> appenderB = Mockito.mock(Appender.class);

        // Initially, neither appender is attached
        assertFalse("Appender A should not be attached initially", attachable.isAttached(appenderA));
        assertFalse("Appender B should not be attached initially", attachable.isAttached(appenderB));

        // Attach appenderA and verify
        attachable.addAppender(appenderA);
        assertTrue("Appender A should be reported as attached after addAppender", attachable.isAttached(appenderA));

        // AppenderB is still not attached
        assertFalse("Appender B should still not be attached", attachable.isAttached(appenderB));

        // Detach appenderA and verify it is no longer attached
        attachable.detachAppender(appenderA);
        assertFalse("Appender A should not be attached after detachAppender", attachable.isAttached(appenderA));
    }
}
