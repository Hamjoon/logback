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
        // Create the object under test
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // 1. When no appender has been added, getAppender should return null
        assertNull("Expected null when no appenders are attached", attachable.getAppender("anyName"));

        // 2. Add a mock appender with a known name
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("testAppender");
        attachable.addAppender(mockAppender);

        // 3. Retrieve the appender by its name – should be the same instance
        Appender<Object> retrieved = attachable.getAppender("testAppender");
        assertSame("The retrieved appender should be the one that was added", mockAppender, retrieved);

        // 4. Query a name that does not exist – should return null
        assertNull("Expected null for a non‑existent appender name", attachable.getAppender("missingAppender"));
    }
}
