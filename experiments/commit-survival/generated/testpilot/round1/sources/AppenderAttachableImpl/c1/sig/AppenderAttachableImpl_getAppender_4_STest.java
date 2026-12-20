package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#getAppender(String)}.
 */
public class AppenderAttachableImpl_getAppender_4_STest {

    @Test
    public void testGetAppender() {
        // Create the attachable implementation for a generic type (Object)
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Mock an appender and give it a known name
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("myAppender");

        // Register the mock appender
        attachable.addAppender(mockAppender);

        // Retrieve the appender by its name – should return the same instance
        Appender<Object> found = attachable.getAppender("myAppender");
        assertSame("Appender retrieved by name should be the same instance that was added", mockAppender, found);

        // Query a name that does not exist – should return null
        assertNull("Requesting a non‑existent appender name should return null", attachable.getAppender("unknown"));
    }
}
