package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AppenderAttachableImpl_getAppender_4_SBTest {

    @Test
    public void testGetAppender() {
        // Create the object under test
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // 1. Null name should return null
        assertNull("getAppender(null) must return null", attachable.getAppender(null));

        // 2. Name not present should return null
        assertNull("getAppender on empty list must return null", attachable.getAppender("nonexistent"));

        // 3. Add a mock appender and verify retrieval by name
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("myAppender");

        attachable.addAppender(mockAppender);

        // Retrieval with correct name
        Appender<Object> found = attachable.getAppender("myAppender");
        assertSame("getAppender should return the exact appender instance that was added", mockAppender, found);

        // Retrieval with a different name should still return null
        assertNull("getAppender with unknown name must return null even after adding an appender",
                attachable.getAppender("otherAppender"));
    }
}
