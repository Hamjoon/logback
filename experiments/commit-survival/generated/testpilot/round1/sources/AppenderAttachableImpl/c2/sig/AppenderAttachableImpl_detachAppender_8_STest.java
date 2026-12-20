package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#detachAppender(String)}.
 */
public class AppenderAttachableImpl_detachAppender_8_STest {

    @Test
    public void testDetachAppender() {
        // Create the attachable implementation for a generic type (Object)
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Mock an appender and give it a name
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("myAppender");

        // Attach the mock appender
        attachable.addAppender(mockAppender);

        // Detach the existing appender – should return true and the appender should be gone
        boolean removed = attachable.detachAppender("myAppender");
        assertTrue("Existing appender should be detached", removed);
        assertNull("Appender should no longer be attached", attachable.getAppender("myAppender"));

        // Attempt to detach a non‑existent appender – should return false
        boolean notRemoved = attachable.detachAppender("nonexistent");
        assertFalse("Non‑existent appender should not be detached", notRemoved);
    }
}
