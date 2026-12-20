package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#getAppender(String)}.
 */
public class AppenderAttachableImpl_getAppender_4_SDTest {

    @Test
    public void testGetAppender() {
        // Create a mock appender with a known name
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("myAppender");

        // Attach the mock appender to a fresh AppenderAttachableImpl instance
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        attachable.addAppender(mockAppender);

        // Verify that the appender can be retrieved by its name
        assertSame("Appender should be returned when the name matches",
                mockAppender, attachable.getAppender("myAppender"));

        // Verify that a non‑existent name yields null
        assertNull("Non‑existent appender name should return null",
                attachable.getAppender("unknown"));
    }
}
