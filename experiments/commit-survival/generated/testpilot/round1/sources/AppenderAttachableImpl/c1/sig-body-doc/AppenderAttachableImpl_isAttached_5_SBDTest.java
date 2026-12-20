package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AppenderAttachableImpl_isAttached_5_SBDTest {

    @Test
    public void testIsAttached() {
        // Create an attachable instance for String events
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // Mock two distinct appenders
        Appender<String> attachedAppender = Mockito.mock(Appender.class);
        Appender<String> nonAttachedAppender = Mockito.mock(Appender.class);

        // Attach only the first appender
        attachable.addAppender(attachedAppender);

        // The attached appender should be reported as attached
        assertTrue("The appender that was added should be reported as attached",
                attachable.isAttached(attachedAppender));

        // The second appender was never added, so it should not be reported as attached
        assertFalse("An appender that was not added should be reported as not attached",
                attachable.isAttached(nonAttachedAppender));

        // Passing null should safely return false
        assertFalse("Null should be reported as not attached",
                attachable.isAttached(null));
    }
}
