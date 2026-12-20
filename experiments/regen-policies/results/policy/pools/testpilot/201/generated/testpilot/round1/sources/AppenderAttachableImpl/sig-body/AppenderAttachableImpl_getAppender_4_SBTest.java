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

        // 2. Name that is not present should return null
        assertNull("getAppender for unknown name must return null", attachable.getAppender("unknown"));

        // 3. Add a mock appender and verify it can be retrieved by its name
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("myAppender");

        // The AppenderAttachableImpl API provides addAppender to register an appender
        attachable.addAppender(mockAppender);

        // Retrieve the appender by the exact name
        Appender<Object> found = attachable.getAppender("myAppender");
        assertSame("getAppender should return the previously added appender", mockAppender, found);

        // 4. A different name should still return null
        assertNull("getAppender for a non‑matching name must return null", attachable.getAppender("another"));
    }
}
