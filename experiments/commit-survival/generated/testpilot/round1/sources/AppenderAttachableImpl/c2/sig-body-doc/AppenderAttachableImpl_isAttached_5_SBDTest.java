package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#isAttached(Appender)}.
 */
public class AppenderAttachableImpl_isAttached_5_SBDTest {

    @Test
    public void testIsAttached() {
        // Create the attachable implementation for a concrete type (String)
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // Mock two distinct appenders
        @SuppressWarnings("unchecked")
        Appender<String> appenderA = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appenderB = (Appender<String>) Mockito.mock(Appender.class);

        // 1. Null argument should return false
        assertFalse("isAttached(null) must return false", attachable.isAttached(null));

        // 2. Before any appender is added, both mock appenders are not attached
        assertFalse("Appender A should not be attached initially", attachable.isAttached(appenderA));
        assertFalse("Appender B should not be attached initially", attachable.isAttached(appenderB));

        // 3. Add appenderA and verify it is reported as attached, while appenderB is still not
        attachable.addAppender(appenderA);
        assertTrue("Appender A should be attached after addAppender", attachable.isAttached(appenderA));
        assertFalse("Appender B should still not be attached", attachable.isAttached(appenderB));

        // 4. Detach appenderA and verify it is no longer attached
        attachable.detachAppender(appenderA);
        assertFalse("Appender A should not be attached after detachAppender", attachable.isAttached(appenderA));
    }
}
