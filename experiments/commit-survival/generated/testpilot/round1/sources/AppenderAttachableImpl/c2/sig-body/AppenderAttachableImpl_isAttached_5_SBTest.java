package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AppenderAttachableImpl_isAttached_5_SBTest {

    @Test
    public void testIsAttached() {
        // Create the object under test
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Mock two distinct appenders
        @SuppressWarnings("unchecked")
        Appender<Object> attachedAppender = (Appender<Object>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> notAttachedAppender = (Appender<Object>) Mockito.mock(Appender.class);

        // Initially, no appender is attached
        assertFalse("null should not be considered attached", attachable.isAttached(null));
        assertFalse("Appender not added yet should not be attached", attachable.isAttached(notAttachedAppender));

        // Add one appender
        attachable.addAppender(attachedAppender);

        // Verify that the added appender is reported as attached
        assertTrue("Appender that was added should be attached", attachable.isAttached(attachedAppender));

        // Verify that a different appender is still not attached
        assertFalse("Different appender should not be attached", attachable.isAttached(notAttachedAppender));
    }
}
