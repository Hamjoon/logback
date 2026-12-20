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
        // Create an attachable instance for a concrete event type (String)
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // Mock two distinct appenders
        @SuppressWarnings("unchecked")
        Appender<String> appenderA = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appenderB = (Appender<String>) Mockito.mock(Appender.class);

        // Attach only appenderA
        attachable.addAppender(appenderA);

        // Verify that isAttached returns true for the attached appender
        assertTrue("Appender A should be reported as attached", attachable.isAttached(appenderA));

        // Verify that isAttached returns false for a non‑attached appender
        assertFalse("Appender B should be reported as not attached", attachable.isAttached(appenderB));

        // Also verify that a null argument is safely handled (should return false)
        assertFalse("Null appender should not be considered attached", attachable.isAttached(null));
    }
}
