package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AppenderAttachableImpl_detachAppender_7_SDTest {

    @Test
    public void testDetachAppender() {
        // Create the attachable implementation for a concrete event type (String)
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // Mock an Appender<String>
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = Mockito.mock(Appender.class);

        // Attach the mock appender
        attachable.addAppender(mockAppender);
        assertTrue("Appender should be attached after addAppender()", attachable.isAttached(mockAppender));

        // Detach the appender – should return true and actually remove it
        boolean firstDetachResult = attachable.detachAppender(mockAppender);
        assertTrue("First detachAppender should return true", firstDetachResult);
        assertFalse("Appender should no longer be attached after successful detach", attachable.isAttached(mockAppender));

        // Attempt to detach again – should return false because it is no longer present
        boolean secondDetachResult = attachable.detachAppender(mockAppender);
        assertFalse("Second detachAppender should return false when appender is not present", secondDetachResult);
    }
}
