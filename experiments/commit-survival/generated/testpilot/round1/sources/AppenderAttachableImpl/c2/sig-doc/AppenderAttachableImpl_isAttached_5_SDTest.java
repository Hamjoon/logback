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
        // Create the attachable object for a concrete type (String)
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // Mock two appenders
        @SuppressWarnings("unchecked")
        Appender<String> attachedAppender = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> notAttachedAppender = (Appender<String>) Mockito.mock(Appender.class);

        // Initially, neither appender is attached
        assertFalse("Appender should not be attached before adding", attachable.isAttached(attachedAppender));
        assertFalse("Appender should not be attached before adding", attachable.isAttached(notAttachedAppender));

        // Add one appender
        attachable.addAppender(attachedAppender);

        // Verify that the added appender is reported as attached
        assertTrue("Appender that was added should be reported as attached", attachable.isAttached(attachedAppender));

        // Verify that a different appender is still reported as not attached
        assertFalse("Appender that was not added should be reported as not attached", attachable.isAttached(notAttachedAppender));

        // Removing the attached appender should make isAttached return false again
        attachable.detachAppender(attachedAppender);
        assertFalse("Appender should not be attached after removal", attachable.isAttached(attachedAppender));
    }
}
